package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroomingStyleVault() {
    var vaultTabIdx by remember { mutableStateOf(0) }
    val vaultTabs = listOf("Hairstyle Vault", "Skincare Guides", "Fragrances & Style Colors")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesomeMotion,
                            contentDescription = "Vault",
                            tint = ChampagneGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AESTHETIC STYLE VAULT",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            letterSpacing = 1.sp,
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = ObsidianBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Sliding tab controls
            TabRow(
                selectedTabIndex = vaultTabIdx,
                containerColor = ObsidianBg,
                contentColor = ChampagneGold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[vaultTabIdx]),
                        color = ChampagneGold
                    )
                }
            ) {
                vaultTabs.forEachIndexed { idx, title ->
                    val isSelected = vaultTabIdx == idx
                    Tab(
                        selected = isSelected,
                        onClick = { vaultTabIdx = idx }
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) ChampagneGold else LightGrayText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                when (vaultTabIdx) {
                    0 -> HairstyleCatalog()
                    1 -> SkincareActiveIngredientsGuide()
                    2 -> FragranceClothingTheory()
                }
            }
        }
    }
}

@Composable
fun HairstyleCatalog() {
    val items = listOf(
        HairstyleInfo(
            "Oval Face Shape (The Blueprint)",
            "Highly versatile. Symmetrical dimensions allow almost any cut.",
            listOf("Middle Part Flow", "Textured Slick-back with high taper", "Classic Side Part"),
            "Clean-shaven or natural stubble to reveal the symmetric jaw."
        ),
        HairstyleInfo(
            "Square Face Shape (Ultimate Masculinity)",
            "Strong jaw breadth and sharp angles. Needs cuts that emphasize the bone shape.",
            listOf("Buzz Cut with low skin fade", "Textured Crew Cut with high taper", "Slicked Back Undercut"),
            "Completely clean-shaven or heavy 5 o'clock stubble to highlight masseter flares."
        ),
        HairstyleInfo(
            "Round Face Shape (Needs Geometry)",
            "Equal width and length with soft boundaries. Needs tall top volume cuts to create height.",
            listOf("Textured Quiff", "French Crop with steep skin drop fade", "Pompadour with high fade"),
            "Short Boxed beard with sharp razor cheek lines to create rectangular shadows."
        ),
        HairstyleInfo(
            "Oblong/Long Face Shape (Needs Width)",
            "Vertically elongated midface. Needs side volume or fringe cuts to reduce vertical thirds.",
            listOf("Messy Fringe or Caesar Cut", "Low-taper textured crop", "Wavy layered middle parting"),
            "Full thicker beard of moderate height to add lateral width to the lower chin."
        ),
        HairstyleInfo(
            "Heart Face Shape (Needs Bottom Balance)",
            "Broad forehead, sharp narrow chin point. Needs cuts that add lateral bulk near temple.",
            listOf("Layered Shag Cut", "Textured Fringe with messy top flow", "Long layered flow"),
            "Full thick beard or mustache to add robust width and bulk to the narrow jaw."
        ),
        HairstyleInfo(
            "Diamond Face Shape (The Model Look)",
            "Wide cheekbones, narrow temple and forehead. Needs soft cuts to balance cheek projections.",
            listOf("Messy Outwards Flow", "Fringe with soft side-tapered scissor cut", "Textured Quiff"),
            "Short stubble on jaw line. Keeps the sharp diamond bone structure prominent."
        )
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(
                "FACE-SHAPE ARCHETYPES & SUITABLE CUTS",
                fontWeight = FontWeight.Black,
                color = ChampagneGold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(items) { info ->
            Card(
                modifier = Modifier.fillMaxWidth().border(0.5.dp, CharcoalGray, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ContentCut, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = info.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = info.description, color = LightGrayText, fontSize = 13.sp)
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "TOP RECOMMENDED CUPS:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChampagneGold)
                    info.cuts.forEach { cut ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(imageVector = Icons.Default.Done, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = cut, color = Color.White, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "IDEAL BEARD COMBINATION:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChampagneGold)
                    Text(text = info.beard, color = LightGrayText, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun SkincareActiveIngredientsGuide() {
    val guides = listOf(
        SkincareTier(
            "Oily / Acne-Prone Skin Program",
            "Focus: Cleanse excess lipids and micro-exfoliate follicular pores to eliminate greasy shine.",
            listOf("Salicylic Acid (BHA 2%): Pennes lipid walls to clean deep blackheads.", "Niacinamide (10%): Constricts pore diameter and regulates sebum production.", "Clay Mask (weekly): Pulls impurities and balances gloss.")
        ),
        SkincareTier(
            "Dry / Flakey Skin Program",
            "Focus: Repair epidermal barrier, locking moisture molecules in deep subcutaneous layers.",
            listOf("Hyaluronic Acid (2%): Holds 1000x its weight in water molecules.", "Ceramides cream: Bonds cell wall barrier elements, locking hydration.", "Glycerin Wash: Non-drying gentle clean without stripping natural lipids.")
        ),
        SkincareTier(
            "Skin Brightening & Tone Perfecting",
            "Focus: Boost cell turnover, perfect light reflection on cheek hollows, and clear micro-scars.",
            listOf("Retinol / Tretinoin (0.05%): Critical cell turnover driver and anti-aging golden standard.", "Vitamin C Serum (15%): Erases dark sunspots and enhances immediate skin brightness.", "Alpha Hydroxy Acids (AHA: Glycolic 7%): Cleans dead top-layer cells.")
        )
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(
                "SKIN REBOOT & MOISTURE PRINCIPLES",
                fontWeight = FontWeight.Black,
                color = ChampagneGold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(guides) { tier ->
            Card(
                modifier = Modifier.fillMaxWidth().border(0.5.dp, CharcoalGray, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Opacity, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = tier.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = tier.description, color = LightGrayText, fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "KEY ACTIVE WORKING INGREDIENTS:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChampagneGold)
                    tier.ingredients.forEach { ing ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 3.dp)) {
                            Text("•", modifier = Modifier.padding(end = 6.dp), color = NeonCyan, fontWeight = FontWeight.Bold)
                            Text(text = ing, color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FragranceClothingTheory() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "FRAGRANCE SCENT CLASSIFICATIONS",
                fontWeight = FontWeight.Black,
                color = ChampagneGold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().border(0.5.dp, CharcoalGray, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("The Fragrance Pyramid Guide", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "An elite scent must correspond to your style archetype. Smelling clean and premium dramatically enhances perceived social dominance and physical attractiveness.",
                        fontSize = 13.sp,
                        color = LightGrayText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text("1. THE FRESH SIGNATURE (Office / Casual)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ChampagneGold)
                    Text("- **Vibe**: Clean, crisp, masculine, ocean minerals.", fontSize = 12.sp, color = LightGrayText)
                    Text("- **Matches**: Bleu de Chanel EDP, Acqua Di Gio Profondo.", fontSize = 12.sp, color = Color.White)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("2. THE WINTER POWERHOUSE (Night Dates / Cold weather)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ChampagneGold)
                    Text("- **Vibe**: Spicy vanilla, honeyed tobacco, rich dark wood, luxury leather.", fontSize = 12.sp, color = LightGrayText)
                    Text("- **Matches**: Tom Ford Tobacco Vanille, Stronger With You Intensely.", fontSize = 12.sp, color = Color.White)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("3. THE QUIET LUXURY HIGH STANDARD", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ChampagneGold)
                    Text("- **Vibe**: Iris, suede leather, luxury sandalwood.", fontSize = 12.sp, color = LightGrayText)
                    Text("- **Matches**: Dior Homme Intense, Le Labo Santal 33.", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        item {
            Text(
                "SEASONAL UNDERTOnES & COLOR THEORY",
                fontWeight = FontWeight.Black,
                color = ChampagneGold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().border(0.5.dp, CharcoalGray, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Understated Wardrobe Coordination", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Determine if your skin has warm, cool, or neutral undertones by looking at wrist venous blood lines. Blue-purple vein lines represent cool undertones; green vein lines represent warm undertones.",
                        fontSize = 13.sp,
                        color = LightGrayText
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(BasaltSurface, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text("COOL VIBES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Obsidian Black\nCharcoal Grey\nRoyal Navy Blue\nIce Silver", fontSize = 11.sp, color = LightGrayText)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(BasaltSurface, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text("WARM VIBES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Beige & Sand\nForest Olive\nWarm Terracotta\nChampagne Gold", fontSize = 11.sp, color = LightGrayText)
                        }
                    }
                }
            }
        }
    }
}

data class HairstyleInfo(val title: String, val description: String, val cuts: List<String>, val beard: String)
data class SkincareTier(val title: String, val description: String, val ingredients: List<String>)
