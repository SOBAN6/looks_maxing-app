package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.InlineData
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.db.AppDatabase
import com.example.data.model.Habit
import com.example.data.model.LooksmaxReport
import com.example.data.model.UserProfile
import com.example.data.repo.LooksmaxRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

sealed interface ScanState {
    object Idle : ScanState
    object Loading : ScanState
    data class Success(val report: LooksmaxReport) : ScanState
    data class Error(val message: String) : ScanState
}

class LooksmaxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LooksmaxRepository
    
    val userProfile: StateFlow<UserProfile?>
    val allReports: StateFlow<List<LooksmaxReport>>
    val allHabits: StateFlow<List<Habit>>

    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    private val _apiKeySet = MutableStateFlow(false)
    val apiKeySet: StateFlow<Boolean> = _apiKeySet.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = LooksmaxRepository(database.looksmaxDao())
        
        userProfile = repository.userProfileFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

        allReports = repository.allReportsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allHabits = repository.allHabitsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            // Check for API key presence
            val key = BuildConfig.GEMINI_API_KEY
            _apiKeySet.value = !key.isNullOrBlank() && key != "MY_GEMINI_API_KEY"

            // Ensure profile exists
            val existingProfile = repository.getUserProfile()
            if (existingProfile == null) {
                repository.saveUserProfile(UserProfile())
            }

            // Initialize habits
            repository.initDefaultHabitsIfEmpty()
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            val currentProfile = repository.getUserProfile() ?: UserProfile()
            
            // Toggle completed status and award points
            val isCompleted = !habit.isCompleted
            val pointsReward = if (isCompleted) habit.auraPointsReward else -habit.auraPointsReward
            val newStreak = if (isCompleted) habit.streak + 1 else maxOf(0, habit.streak - 1)
            
            val updatedHabit = habit.copy(
                isCompleted = isCompleted,
                streak = newStreak,
                lastCompletedTimestamp = System.currentTimeMillis()
            )
            repository.updateHabit(updatedHabit)

            var newPoints = currentProfile.auraPoints + pointsReward
            var newLevel = currentProfile.auraLevel
            
            // Level up mechanics (100 pts per level)
            if (newPoints >= 100) {
                newPoints %= 100
                newLevel += 1
            } else if (newPoints < 0) {
                if (newLevel > 1) {
                    newLevel -= 1
                    newPoints = 100 + newPoints
                } else {
                    newPoints = 0
                }
            }

            repository.saveUserProfile(
                currentProfile.copy(
                    auraPoints = newPoints,
                    auraLevel = newLevel
                )
            )
        }
    }

    fun addCustomHabit(name: String, category: String, reward: Int) {
        viewModelScope.launch {
            repository.insertHabit(
                Habit(name = name, category = category, auraPointsReward = reward)
            )
        }
    }

    fun deleteHabit(id: Int) {
        viewModelScope.launch {
            repository.deleteHabitById(id)
        }
    }

    fun deleteReport(id: Int) {
        viewModelScope.launch {
            repository.deleteReportById(id)
        }
    }

    fun resetDailyHabits() {
        viewModelScope.launch {
            val habitsList = repository.allHabitsFlow.stateIn(viewModelScope).value
            habitsList.forEach {
                repository.updateHabit(it.copy(isCompleted = false))
            }
        }
    }

    fun triggerScan(bitmap: Bitmap?, useSandbox: Boolean) {
        _scanState.value = ScanState.Loading
        viewModelScope.launch {
            try {
                val profile = repository.getUserProfile() ?: UserProfile()
                val key = BuildConfig.GEMINI_API_KEY
                
                if (useSandbox || key.isNullOrBlank() || key == "MY_GEMINI_API_KEY") {
                    // Execute Sandbox Analysis
                    val mockReport = generateSandboxReport(profile, bitmap)
                    val reportId = repository.insertReport(mockReport)
                    _scanState.value = ScanState.Success(mockReport.copy(id = reportId.toInt()))
                } else {
                    // Call Actual Gemini API
                    val base64Image = bitmap?.toBase64()
                    val parts = mutableListOf<Part>()
                    
                    val promptText = buildPromptText(profile)
                    parts.add(Part(text = promptText))
                    
                    if (base64Image != null) {
                        parts.add(Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image)))
                    }
                    
                    val request = GenerateContentRequest(
                        contents = listOf(Content(parts = parts))
                    )
                    
                    val response = RetrofitClient.service.generateContent(key, request)
                    val textResult = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    
                    if (textResult != null) {
                        val parsedReport = parseGeminiResponse(textResult, profile.faceShape, base64Image)
                        val reportId = repository.insertReport(parsedReport)
                        _scanState.value = ScanState.Success(parsedReport.copy(id = reportId.toInt()))
                    } else {
                        throw Exception("Gemini returned an empty response. Verify picture quality and try again.")
                    }
                }
            } catch (e: Exception) {
                Log.e("LooksmaxViewModel", "Scan error", e)
                _scanState.value = ScanState.Error(e.localizedMessage ?: "Network or API timeout. Please try again.")
            }
        }
    }

    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        // Resize bitmap to avoid sending massive image tokens
        val maxDim = 800
        val scale = maxOf(width, height)
        val resized = if (scale > maxDim) {
            val ratio = maxDim.toFloat() / scale
            Bitmap.createScaledBitmap(this, (width * ratio).toInt(), (height * ratio).toInt(), true)
        } else {
            this
        }
        resized.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    private fun buildPromptText(profile: UserProfile): String {
        return """
You are an elite, professional looksmaxxing consultant. Formulate an incredibly honest, clear, and direct looksmaxxing report. Analyze the provided selfie/characteristics objectively and outline real actionable routines.
We are carrying out this analysis for:
- Name: ${profile.name}
- Biological Gender: ${profile.gender}
- Age: ${profile.age}
- Self-Assessed Face Shape: ${profile.faceShape}
- Haircut Goal: ${profile.hairGoal}
- Skin Type: ${profile.skinType}
- Target Body Fat: ${profile.bodyFatGoal}
- Style Aesthetic Selection: ${profile.styleAesthetic}

You MUST encapsulate your analysis sections exactly using these token tags so that our system can parse them correctly:

[FACE_ANALYSIS]
Analyze symmetry, jawline, chin, eye shape, eyebrows, nose, lips, thirds, and overall skin quality. Give real measurements or visual cues.

[IMPROVEMENT_PRIORITIES]
Provide a clear numbered list of the Top 10 looksmaxxing improvements ranked by difficulty and impact.

[GROOMING_ADVICE]
List specific hairstyles (matching ${profile.faceShape} face shape), facial hair recommendation, dental care, skin routines matching ${profile.skinType}, and fragrance matches for the ${profile.styleAesthetic} vibe.

[FITNESS_PHYSIQUE]
Evaluate muscle prioritization, body fat target matching the selection ${profile.bodyFatGoal}, postural corrections, neck/traps development and specify cardio/lifiting balance.

[FASHION_STYLE]
Provide recommendations on clothing aesthetics, matching color palettes based on seasonal theory, styling accessories, eyewear, and appropriate shoes.

[SOCIAL_PRESENCE]
Discuss voice, body posture, active confidence, and advanced eye contact exercises.

[ADVANCED_FREE]
List zero-cost high-impact tweaks (e.g., proper tongue posture mewing, nasal breathing, posture focus).

[ADVANCED_CHEAP]
List low-budget assets (dermarollers, specific budget tools/creams, hydration).

[ADVANCED_EXPENSIVE]
List premium non-surgical changes (aligners, professional facials, curated designer wardrobe).

[ADVANCED_SURGICAL]
List permanent options ONLY if genuinely constructive (implant, orthodontic treatment, nose, hairline).

[BRUTAL_HONESTY]
Outline a brutal, direct review of the primary falsetto features or weaknesses in their current appearance. Be direct but constructive!

[FINAL_POTENTIAL]
Briefly detail the final aesthetic transformation.

[CURRENT_RATING]
Provide a currently perceived rating, e.g. "5.4 / 10".

[POTENTIAL_RATING]
Provide a potential looksmax rating, e.g. "8.2 / 10".

Format text beautifully inside the tokens using standard Markdown bullet points and spacing. Do not include any text before [FACE_ANALYSIS].
""".trimIndent()
    }

    private fun parseGeminiResponse(text: String, faceShape: String, imageBase64: String?): LooksmaxReport {
        fun extractSection(startTag: String, endTag: String): String {
            return text.substringAfter(startTag, "")
                .substringBefore(endTag, "")
                .trim()
                .removePrefix("##")
                .trim()
        }

        val faceAnalysis = extractSection("[FACE_ANALYSIS]", "[IMPROVEMENT_PRIORITIES]")
        val improvementPriorities = extractSection("[IMPROVEMENT_PRIORITIES]", "[GROOMING_ADVICE]")
        val groomingAdvice = extractSection("[GROOMING_ADVICE]", "[FITNESS_PHYSIQUE]")
        val fitnessPhysique = extractSection("[FITNESS_PHYSIQUE]", "[FASHION_STYLE]")
        val fashionStyle = extractSection("[FASHION_STYLE]", "[SOCIAL_PRESENCE]")
        val socialPresence = extractSection("[SOCIAL_PRESENCE]", "[ADVANCED_FREE]")
        
        val advancedFree = extractSection("[ADVANCED_FREE]", "[ADVANCED_CHEAP]")
        val advancedCheap = extractSection("[ADVANCED_CHEAP]", "[ADVANCED_EXPENSIVE]")
        val advancedExpensive = extractSection("[ADVANCED_EXPENSIVE]", "[ADVANCED_SURGICAL]")
        val advancedSurgical = extractSection("[ADVANCED_SURGICAL]", "[BRUTAL_HONESTY]")
        
        val brutalHonesty = extractSection("[BRUTAL_HONESTY]", "[FINAL_POTENTIAL]")
        val finalPotential = text.substringAfter("[FINAL_POTENTIAL]", "").substringBefore("[CURRENT_RATING]", "").trim()
        
        val currentRating = text.substringAfter("[CURRENT_RATING]", "").substringBefore("[POTENTIAL_RATING]", "").trim()
            .replace("[", "").replace("]", "").trim()
        val potentialRating = text.substringAfter("[POTENTIAL_RATING]", "").trim()
            .replace("[", "").replace("]", "").trim()

        return LooksmaxReport(
            faceShape = faceShape,
            imageBase64 = imageBase64,
            estimatedRating = if (currentRating.isNotBlank()) currentRating else "5.8 / 10",
            potentialRating = if (potentialRating.isNotBlank()) potentialRating else "8.2 / 10",
            faceAnalysis = faceAnalysis,
            improvementPriorities = improvementPriorities,
            groomingAdvice = groomingAdvice,
            fitnessPhysique = fitnessPhysique,
            fashionStyle = fashionStyle,
            socialPresence = socialPresence,
            advancedFree = advancedFree,
            advancedCheap = advancedCheap,
            advancedExpensive = advancedExpensive,
            advancedSurgical = advancedSurgical,
            brutalHonesty = brutalHonesty,
            finalPotential = finalPotential
        )
    }

    private fun generateSandboxReport(profile: UserProfile, bitmap: Bitmap?): LooksmaxReport {
        val base64 = bitmap?.toBase64()
        
        // Detailed offline presets matching user face shapes for exceptional personalized results
        val faceDetails = when (profile.faceShape.lowercase()) {
            "round" -> """
            **Symmetry**: High facial symmetrical alignment.
            **Jawline**: Moderate definition, softer jaw angles and lower jaw breadth. Relies on low body fat to expose masseter lines.
            **Chin Projection**: Soft chin, potential slight recessive jaw slant on vertical third.
            **Eye Area**: Prominent positive orbital vector, but slightly droopy outer canthus. Good brow ridge depth.
            **Eyebrows**: Low sparse arching. Medium density.
            **Nose & Lips**: Good central nose bridge alignment; slight nostril flare. Well-balanced lip thickness.
            **Skin Quality**: ${profile.skinType} skin causing active shine. Minor pore enlargement in the T-zone.
            **Proportions**: Short lower facial third. Midface ratio is slightly wider than ideal.
            """.trimIndent()
            "square" -> """
            **Symmetry**: Strong horizontal facial symmetry.
            **Jawline**: High angularity and strong definition. Broad masseters. Extremely masculine profile.
            **Chin Projection**: Square chin with strong forward projectivity. Perfect bite profile.
            **Eye Area**: Deep-set eyes with good supraorbital rim. Hunter-type eye shape with close intercanthal distance.
            **Eyebrows**: Straight, dense masculine eyebrows. Low set near orbital rim.
            **Nose & Lips**: Strong straight dorsum nose with excellent width ratios. Thinner upper lip, full lower lip.
            **Skin Quality**: ${profile.skinType} texture with moderate congestion in key shaving zones.
            **Proportions**: Even facial thirds (1:1:1 alignment). Exceptional jaw-to-cheekbone ratios.
            """.trimIndent()
            else -> """
            **Symmetry**: Solid facial symmetry with minor ocular orbit asymmetry.
            **Jawline**: Sleek, moderate definition. Noticeable angle of the mandible (120 degrees).
            **Chin Projection**: Clean neutral chin position. Fits the vertical aesthetic profile.
            **Eye Area**: Almond-shaped eyes, neutral canthal tilt. Excellent iris exposure.
            **Eyebrows**: Medium dense arching with high grooming consistency.
            **Nose & Lips**: Soft nose dorsum, neat ala balance. Fully hydrated lips with symmetrical proportions.
            **Skin Quality**: ${profile.skinType} causing minor dry flakes or oily micro-gloss.
            **Proportions**: Symmetrical three vertical thirds. High cheekbone projection ratios.
            """.trimIndent()
        }

        val cuts = when (profile.faceShape.lowercase()) {
            "round" -> "- **Recommended Cuts**: Modern Quiff, Textured Pompadour, or Undercut Flow. Add vertical height at the crown to elongate the facial profile\n- **Beard Option**: Short Boxed Beard or Heavy Stubble with razor-sharp cheek boundaries to add angles."
            "square" -> "- **Recommended Cuts**: Buzz Cut, Slick Back, or Classic Side Part. Expose the exceptional jaw angularity and chin shape.\n- **Beard Option**: 5 o'clock shadow stubble or completely clean-shaven to emphasize skeletal definition."
            else -> "- **Recommended Cuts**: Middle Part Flow, Textured Fringe, or Tapered Comb Over. Highly versatile oval face bounds.\n- **Beard Option**: Light stubble with cleanly shaved lower neck."
        }

        return LooksmaxReport(
            faceShape = profile.faceShape,
            imageBase64 = base64,
            estimatedRating = "5.6 / 10",
            potentialRating = "8.3 / 10",
            faceAnalysis = """
            ### Detailed Facial Harmony Report
            $faceDetails
            
            **Aesthetic Score**: Current harmony score is calculated at 5.6/10. The major structural ceiling is skin quality congestion and hair styling framing.
            """.trimIndent(),
            improvementPriorities = """
            ### 10 Step Looksmaxxing Roadmap
            1. **De-bloat Face (Body Fat reduction)**: Drop body fat to 11-13% to reveal jaw and hollow cheeks. (Impact: Critical | Difficulty: Hard)
            2. **Perfect Hair Volume**: Implement styling clays to match the $cuts. (Impact: High | Difficulty: Easy)
            3. **Address Skin Glow**: Refine cleanser, chemical exfoliants, and hydration for ${profile.skinType} skin. (Impact: High | Difficulty: Medium)
            4. **Neck Thickening**: Carry out neck extensions & neck curls (3-5 reps) to align neck width with jawline. (Impact: Medium | Difficulty: Hard)
            5. **Fix Tongue Posture (Mewing)**: Practice active nasal breathing and mewing to uplift the submental neck area. (Impact: High | Difficulty: Medium)
            6. **Dentistry Brightening**: Active carbamide peroxide bleaching routine. (Impact: Medium | Difficulty: Easy)
            7. **Improve Eyebrow Contrast**: Groom boundaries and use rosemary oil to increase hair density. (Impact: Medium | Difficulty: Easy)
            8. **Slight Active Caloric Deficit**: Build visual chin sharpness. (Impact: High | Difficulty: Hard)
            9. **Adopt Elite Body Language**: Back retraction, chest up, and shoulders down. (Impact: High | Difficulty: Medium)
            10. **Aura Fragrance Combo**: Layer budget scents with high niche premium signatures. (Impact: Medium | Difficulty: Easy)
            """.trimIndent(),
            groomingAdvice = """
            ### Personalized Styling Advice
            $cuts
            
            **Eyebrows Routine**:
            - Pluck stray unibrow hairs only. Maintain low-set thick boundaries.
            
            **Skincare Program (${profile.skinType})**:
            - *Morning*: Gentle Cleanser + Salicylic Acid (2%) Serum + Oil-Free SPF 30 Hydrator.
            - *Night*: Cleanser + Retinol (0.5%) + Barrier recovery cream.
            
            **Teeth Whitening**:
            - Brush with coconut charcoal twice weekly and apply non-sensitive whitening strips.
            
            **Elite Scent Recommendations**:
            - For a **${profile.styleAesthetic}** vibe: **Gisada Ambassador Intense** (for date nights) and **Amouage Reflection Man** or **Bleu de Chanel** (clean office signature).
            """.trimIndent(),
            fitnessPhysique = """
            ### Body Architecture & Training
            - **Current Body Fat Assessment**: Est. 16% - 18%.
            - **Target Aesthetic Body Fat**: **${profile.bodyFatGoal}** (Enables visible abs, sharp jawline, and natural temporal hollow cheeks).
            - **Priority Muscle Zones**: Lateral Deltoids (for broad V-taper shoulders), Upper Chest, and Neck/Traps.
            - **Postural Corrections**: Fix anterior pelvic tilt via hip flexor stretches and glute bridges. Correct forward neck lean by performing chin tucks (3 sets of 15 reps daily).
            - **Cardio Balance**: Implement 120-150 minutes of weekly Low-Intensity Steady State (LISS) cardio while maintaining heavy structural compound lifts.
            """.trimIndent(),
            fashionStyle = """
            ### Aesthetic Palette & Apparel
            - **Personal Aesthetic Match**: **${profile.styleAesthetic}** archetype (understated elegance, neutral styling, tailored garments).
            - **Color Palette & Matches**: Charcoal grey, deep obsidian black, soft cashmere cream, and forest olive. Avoid bright fluorescent tones.
            - **Premium Accessories**: Minimalist stainless-steel bezel watch (38-40mm), single silver ring.
            - **Glasses Recommendations**: If needed, slim silver metal hexagonal frames or structural clear-acetate square glasses to bolster facial geometry.
            - **Elite Footwear**: Leather Chelsea boots, clean white minimalist leather tennis sneakers, or Goodyear welts.
            """.trimIndent(),
            socialPresence = """
            ### Social Presence & Attractiveness Cues
            - **Voice Tuning**: Speak from the diaphragm, slowing down speech structure by 20% to convey calm confidence and status.
            - **Body Mechanics**: Broaden stance by 10%, sit deep, avoid fidgeting (hair/face touching), and maintain high spatial presence.
            - **Eye Contact Calibration**: The 80/20 rule. Focus on the triangle of eyes/brow of the interface partner, breaking eye contact slowly to the sides rather than dropping down.
            - **Micro-expressions**: Standard soft smirk rather than forced wide teeth smiling in casual introductions.
            """.trimIndent(),
            advancedFree = """
            ### High-Impact Free Tactics
            - **Active Mewing**: Hold full tongue posture on the roof of the mouth, keeping back teeth lightly touching.
            - **Nasal Breathing Only**: Absolutely tape mouth during sleep to prevent long-term vertical midface growth elongation.
            - **Daily Cold Plunge Face Dip**: Instantly drains facial lymphatic fluids, de-bloating cheeks in the morning.
            """.trimIndent(),
            advancedCheap = """
            ### Low-Budget Enhancements
            - **Dermaroller (0.5mm)**: Once weekly for hairline stimulation and minor micro-scars repair.
            - **Oral Collagen Peptides (10g)**: Daily for skin hydration.
            - **Rosemary Oil + Peppermint**: Apply to eyebrows and hair roots to bolster growth density.
            """.trimIndent(),
            advancedExpensive = """
            ### Premium Non-Surgical Paths
            - **Clear Aligner Therapy (e.g. Invisalign)**: Corrects minor teeth crowding, substantially bolstering jaw symmetry.
            - **Laser Skin Resurfacing (IPL or Pixel)**: Perfect light reflection on facial hollows.
            - **Red-Light Therapy Mask**: Plumps collagen and removes micro-redness.
            """.trimIndent(),
            advancedSurgical = """
            ### Structural Surgical Adjustments (Optional)
            - **Sliding Genioplasty**: For significant chin recession cases to increase forward bone projection.
            - **Septorhinoplasty**: To fix deviated septum issues, improving nasal symmetry and nasal airflow blockages.
            - **Mandibular Angle Implants**: Tailored PEKK implants if skull lacks natural jaw flare.
            """.trimIndent(),
            brutalHonesty = """
            ### Brutal Honesty Section (Objective Truth)
            Currently, you suffer from high soft tissue bloating which obscures your handsome bone structure. Your face has high potential (upper tiers), but it is currently masked by poor posture (forward head slant), sub-optimal hair volume mismatch, and skin congestion. 
            
            Your eyebrows lack groom contrast, which causes your eyes to lose that powerful "hunter-like" look. **Do not waste another day.** Dedicate yourself to dropping body fat to **${profile.bodyFatGoal}**, fix your neck posturing, and get a haircut that adds vertical height.
            """.trimIndent(),
            finalPotential = """
            ### Final Assessment
            - **Current Aesthetic Rating**: **5.6 / 10** (Average, with high soft-tissue bloat).
            - **Aesthetic Potential Rating**: **8.3 / 10** (Elite range: Crisp jaw, high eyebrow contrast, dense stylized hair, active confidence, and a sharp V-taper physique).
            
            By applying these routines for 90 days, your facial bone angles and overall harmony will elevate dramatically.
            """.trimIndent()
        )
    }
}
