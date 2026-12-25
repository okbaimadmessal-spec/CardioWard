package com.cardioward.local.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.Comorbidity
import com.cardioward.local.data.local.entity.NyhaClass
import com.cardioward.local.data.local.entity.PrimaryCardiologyDiagnosis
import com.cardioward.local.ui.theme.CardioTheme
import com.cardioward.local.ui.theme.CardioThemeToggleButton
import kotlinx.coroutines.delay
import kotlin.math.cbrt
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ClinicalProtocolSection(val title: String, val badge: String) {
    ECG_SCORES("ECG", "⚡ 19"),
    CMP_SCORES("CMP & MSD", "🫀 8"),
    ECHO_CARDIOPATHY("Écho Guides", "📐 16"),
    PSE_USIC("PSE Cardio", "💉 10"),
    CLINICAL_SIGNS("Signes", "🔍 8"),
    CARDIOLOGY_SCORES("Cardiologie", "🩺 10"),
    NEPHROLOGY_SCORES("Néphro & IRA", "💧 5"),
    PULMONARY_SCORES("Pneumo & EP", "🫁 9"),
    ADULT_CPR("Code Bleu ACLS", "🚨 RCP")
}

private val DeepNavy: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
private val AccentBlue: Color
    @Composable get() = CardioTheme.colors.info
private val AlertCrimson: Color
    @Composable get() = CardioTheme.colors.critical
private val EmeraldOk: Color
    @Composable get() = CardioTheme.colors.stable
private val AmberWarn: Color
    @Composable get() = CardioTheme.colors.warning
private val NephroTeal: Color
    @Composable get() = MaterialTheme.colorScheme.secondary
private val EchoViolet: Color
    @Composable get() = MaterialTheme.colorScheme.primary
private val EcgGold: Color
    @Composable get() = CardioTheme.colors.warning
private val CmpRose: Color
    @Composable get() = MaterialTheme.colorScheme.primary

/**
 * Hub clinique interactif au lit du malade : Algorithme ACLS de Réanimation de l'Adulte,
 * 24 Scores de Spécialité (Cardiologie, Néphrologie, Pneumo/MTEV) et Guide Diagnostique Échocardiographique.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClinicalProtocolsScreen(
    initialSection: ClinicalProtocolSection = ClinicalProtocolSection.ADULT_CPR,
    chart: PatientCompleteChart? = null,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
                    }
                },
                title = {
                    Text(
                        text = "Scores & Protocoles",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    CardioThemeToggleButton(tint = Color.White)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardioTheme.colors.headerGradientStart)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClinicalProtocolsContent(
                initialSection = initialSection,
                chart = chart
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

/**
 * Contenu interactif réutilisable pouvant être intégré dans l'onglet Scores d'un patient.
 */
@Composable
fun ClinicalProtocolsContent(
    initialSection: ClinicalProtocolSection = ClinicalProtocolSection.CARDIOLOGY_SCORES,
    chart: PatientCompleteChart? = null
) {
    var activeSection by remember { mutableStateOf(initialSection) }

    // Sélecteur d'onglets de sections supérieures
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ClinicalProtocolSection.entries.forEach { section ->
            val selected = activeSection == section
            val chipColor = when (section) {
                ClinicalProtocolSection.ECG_SCORES -> EcgGold
                ClinicalProtocolSection.CMP_SCORES -> CmpRose
                ClinicalProtocolSection.ECHO_CARDIOPATHY -> EchoViolet
                ClinicalProtocolSection.PSE_USIC -> NephroTeal
                ClinicalProtocolSection.CLINICAL_SIGNS -> AccentBlue
                ClinicalProtocolSection.CARDIOLOGY_SCORES -> MaterialTheme.colorScheme.primary
                ClinicalProtocolSection.NEPHROLOGY_SCORES -> NephroTeal
                ClinicalProtocolSection.PULMONARY_SCORES -> AccentBlue
                ClinicalProtocolSection.ADULT_CPR -> AlertCrimson
            }
            FilterChip(
                selected = selected,
                onClick = { activeSection = section },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = chipColor.copy(alpha = if (selected) 0.22f else 0.14f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = section.badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = chipColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = section.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                },
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = CardioTheme.colors.cardBorder,
                    selectedBorderColor = chipColor,
                    selectedBorderWidth = 1.5.dp
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = chipColor.copy(alpha = 0.16f),
                    selectedLabelColor = chipColor
                )
            )
        }
    }

    when (activeSection) {
        ClinicalProtocolSection.ECG_SCORES -> EcgScoresView(chart = chart)
        ClinicalProtocolSection.CMP_SCORES -> CardiomyopathiesScoresView(chart = chart)
        ClinicalProtocolSection.ECHO_CARDIOPATHY -> EchoCardiopathyGuideContent()
        ClinicalProtocolSection.PSE_USIC -> IcuSyringePumpPseView(chart = chart)
        ClinicalProtocolSection.CLINICAL_SIGNS -> ClinicalSignsAndSemiologyView()
        ClinicalProtocolSection.CARDIOLOGY_SCORES -> AdditionalCardioScoresView(chart = chart)
        ClinicalProtocolSection.NEPHROLOGY_SCORES -> NephrologyScoresView(chart = chart)
        ClinicalProtocolSection.PULMONARY_SCORES -> PulmonaryAndVteScoresView(chart = chart)
        ClinicalProtocolSection.ADULT_CPR -> AdultCprAlgorithmView()
    }
}

// =============================================================================================
// 1. ARRÊT CARDIAQUE DE L'ADULTE • ALGORITHME ACLS / ERC & CHRONOMÈTRES EN DIRECT
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdultCprAlgorithmView() {
    var isCodeRunning by remember { mutableStateOf(false) }
    var totalElapsedSec by remember { mutableIntStateOf(0) }
    var cycleElapsedSec by remember { mutableIntStateOf(0) }
    var epiElapsedSec by remember { mutableIntStateOf(0) }
    var epiGivenCount by remember { mutableIntStateOf(0) }
    var shockCount by remember { mutableIntStateOf(0) }
    var amioCount by remember { mutableIntStateOf(0) }
    var cycleNumber by remember { mutableIntStateOf(1) }
    var selectedPathwayShockable by remember { mutableStateOf(true) }

    val checkedReversibleCauses = remember { mutableStateListOf<String>() }
    val checkedRoscSteps = remember { mutableStateListOf<String>() }
    val expandedCprSections = remember { mutableStateListOf<String>() }
    fun isCprOpen(id: String) = id in expandedCprSections
    fun toggleCpr(id: String) {
        if (id in expandedCprSections) {
            expandedCprSections.remove(id)
        } else {
            expandedCprSections.clear()
            expandedCprSections.add(id)
        }
    }

    LaunchedEffect(isCodeRunning) {
        while (isCodeRunning) {
            delay(1000L)
            totalElapsedSec++
            cycleElapsedSec++
            if (epiGivenCount > 0) {
                epiElapsedSec++
            }
        }
    }

    fun formatSec(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return "%02d:%02d".format(m, s)
    }

    val cycleRemainingSec = (120 - cycleElapsedSec).coerceAtLeast(0)
    val isCycleDue = cycleElapsedSec >= 120
    val isEpiDue = epiGivenCount > 0 && epiElapsedSec >= 180 // 3 minutes

    val cardioColors = CardioTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isCycleDue || isEpiDue) 2.dp else 1.dp, if (isCycleDue || isEpiDue) AlertCrimson else cardioColors.cardBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFB71C1C), Color(0xFF880E4F))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ARRÊT CARDIAQUE DE L'ADULTE • ACLS / ERC",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Sécurité • Vérifier conscience • Appeler à l'aide & Chariot d'Urgence • Pouls carotidien (≤10 s)",
                                fontSize = 12.sp,
                                color = Color(0xFFFFCDD2)
                            )
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Cycle #$cycleNumber",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimerMetricBox(
                        title = "TEMPS TOTAL",
                        value = formatSec(totalElapsedSec),
                        subtitle = if (isCodeRunning) "En cours" else "En pause",
                        isAlert = false,
                        modifier = Modifier.weight(1f)
                    )
                    TimerMetricBox(
                        title = "CYCLE RCP",
                        value = formatSec(cycleRemainingSec),
                        subtitle = if (isCycleDue) "Contrôle rythme !" else "Cycle 2 min",
                        isAlert = isCycleDue,
                        modifier = Modifier.weight(1f)
                    )
                    TimerMetricBox(
                        title = "ADRÉNALINE",
                        value = if (epiGivenCount == 0) "00:00" else formatSec(epiElapsedSec),
                        subtitle = when {
                            epiGivenCount == 0 -> "Non injectée (0)"
                            isEpiDue -> "À injecter ! ($epiGivenCount)"
                            else -> "Doses : $epiGivenCount"
                        },
                        isAlert = isEpiDue,
                        modifier = Modifier.weight(1f)
                    )
                }

                LinearProgressIndicator(
                    progress = { (cycleElapsedSec / 120f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isCycleDue) AlertCrimson else EmeraldOk,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isCodeRunning = !isCodeRunning },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCodeRunning) Color(0xFFB45309) else Color(0xFF047857),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                if (isCodeRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isCodeRunning) "Pause Chrono" else "Lancer Chrono",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = {
                                cycleElapsedSec = 0
                                cycleNumber++
                                if (!isCodeRunning) isCodeRunning = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cardioColors.headerGradientEnd,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Cycle 2-Min",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                shockCount++
                                cycleElapsedSec = 0
                                if (!isCodeRunning) isCodeRunning = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDC2626),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Choc ($shockCount)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = {
                                epiGivenCount++
                                epiElapsedSec = 0
                                if (!isCodeRunning) isCodeRunning = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0369A1),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "+ Adrénaline ($epiGivenCount)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { amioCount++ },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "+ Amiodarone ($amioCount)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavy,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                isCodeRunning = false
                                totalElapsedSec = 0
                                cycleElapsedSec = 0
                                epiElapsedSec = 0
                                epiGivenCount = 0
                                shockCount = 0
                                amioCount = 0
                                cycleNumber = 1
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Réinitialiser",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavy,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardioColors.stableContainer),
        border = BorderStroke(1.dp, cardioColors.stable.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "CRITÈRES DE RCP DE HAUTE QUALITÉ (AHA / ERC)",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cardioColors.stable
            )
            Text("• Comprimer fort (profondeur 5–6 cm) et vite (fréquence 100–120/min)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text("• Permettre une décompression thoracique complète entre chaque compression ; minimiser les interruptions (< 10 s)", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text("• Sans voie aérienne avancée : 30 compressions : 2 insufflations | Avec voie aérienne avancée : 1 insufflation toutes les 6 s (10/min) avec compressions continues", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text("• Capnographie continue : Si PETCO₂ < 10 mmHg, optimiser la qualité du massage ; une ascension brutale à ≥ 35–40 mmHg indique une RACS (ROSC)", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }

    AclsCprAlgorithmFigure()

    ToggleableClinicalListCard(
        badge = if (selectedPathwayShockable) "RYTHME CHOCABLE" else "NON CHOCABLE",
        title = "Voies Algorithmiques ACLS (FV / TV sans pouls vs Asystolie / AEP)",
        subtitle = "Appuyez pour basculer entre la voie Chocable (Défibrillation) et Non Chocable (Adrénaline précoce)",
        liveMetricBadge = if (selectedPathwayShockable) "FV / TV sp" else "Asystolie / AEP",
        isMetricAlert = selectedPathwayShockable,
        accentColor = if (selectedPathwayShockable) AlertCrimson else AccentBlue,
        expanded = isCprOpen("PATHWAY"),
        onToggle = { toggleCpr("PATHWAY") }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { selectedPathwayShockable = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedPathwayShockable) Color(0xFFDC2626) else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (selectedPathwayShockable) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("CHOCABLE (FV / TV sp)", fontWeight = FontWeight.ExtraBold)
            }

            Button(
                onClick = { selectedPathwayShockable = false },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!selectedPathwayShockable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (!selectedPathwayShockable) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("NON CHOCABLE (AEP / Asystolie)", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (selectedPathwayShockable) {
            AlgorithmStepRow("1", "Délivrer le 1er Choc Immédiatement", "Biphasique : 120–200 J (ou énergie maximale du défibrillateur) ; Monophasique : 360 J. Reprendre immédiatement le massage après le choc sans vérifier le pouls.", "CHOC #1")
            AlgorithmStepRow("2", "2 Minutes de RCP de Haute Qualité + Accès IV / IO", "Vérifier le rythme après 2 minutes. Si toujours FV/TV sans pouls, charger le défibrillateur pendant les compressions.", "2 MIN RCP")
            AlgorithmStepRow("3", "Délivrer le 2e Choc → Reprendre RCP + Adrénaline", "Reprendre la RCP immédiatement pendant 2 min. Administrer Adrénaline 1 mg IV/IO toutes les 3 à 5 minutes. Envisager voie aérienne avancée et capnographie.", "CHOC #2 + ADRÉ")
            AlgorithmStepRow("4", "Délivrer le 3e Choc → Reprendre RCP + Antiarythmique", "• Amiodarone : 1re dose 300 mg IV/IO bolus ; 2e dose 150 mg IV/IO.\n• OU Lidocaïne : 1re dose 1–1,5 mg/kg IV/IO ; 2e dose 0,5–0,75 mg/kg.\n• Pour Torsades de Pointes (TV polymorphe) : Sulfate de Magnésium 1–2 g IV/IO.", "CHOC #3 + AMIO")
            AlgorithmStepRow("5", "Considérations en cas de FV / TV Réfractaire", "Rechercher et traiter les causes réversibles (4H & 4T ci-dessous), vérifier le positionnement des palettes (antéro-postérieur ou double choc séquentiel si protocole), envisager ECPR / coronarographie urgente si étiologie ischémique suspectée.", "CAUSES RÉVERSIBLES")
        } else {
            AlgorithmStepRow("1", "RCP Immédiate + Adrénaline au plus vite", "Administrer Adrénaline 1 mg IV/IO dès que possible (une injection très précoce dans les rythmes non chocables améliore la survie). Répéter toutes les 3–5 minutes.", "ADRÉ 1 MG PRÉCOCE")
            AlgorithmStepRow("2", "2 Minutes de RCP de Haute Qualité", "Établir un accès IV ou intra-osseux (IO). Envisager voie aérienne avancée et capnographie continue. Ne pas interrompre les compressions > 10 secondes.", "2 MIN RCP")
            AlgorithmStepRow("3", "Contrôle du Rythme toutes les 2 Minutes", "• Si le rythme reste Non Chocable : Reprendre immédiatement la RCP et rechercher activement les causes réversibles (4H & 4T).\n• Si le rythme se convertit en Chocable (FV/TV) : Basculer immédiatement sur la voie chocable et délivrer le choc.", "RÉÉVALUATION")
            AlgorithmStepRow("4", "Échographie ciblée au chevet (POCUS) pendant le contrôle du rythme", "Rechercher une tamponnade péricardique (péricardiocentèse urgente), une embolie pulmonaire massive (cœur pulmonaire aigu → thrombolyse), un pneumothorax compressif, ou une hypovolémie sévère.", "POCUS / 4H & 4T")
        }
    }

    ToggleableClinicalListCard(
        badge = "4H & 4T",
        title = "Checklist des Causes Réversibles — Les 4H & 4T",
        subtitle = "Cochez et traitez les étiologies réversibles d'arrêt cardiaque au lit du malade",
        liveMetricBadge = "${checkedReversibleCauses.size}/10 Cochées",
        isMetricAlert = checkedReversibleCauses.isNotEmpty(),
        accentColor = AmberWarn,
        expanded = isCprOpen("5H5T"),
        onToggle = { toggleCpr("5H5T") }
    ) {
        val reversibleCauses = listOf(
            "H1" to ("Hypovolémie" to "Remplissage cristalloïde rapide IV/IO, culots globulaires en urgence si choc hémorragique, bilan vasculaire."),
            "H2" to ("Hypoxie" to "Ventilation en FiO₂ 100%, vérification du positionnement de la sonde d'intubation par capnographie, auscultation symétrique."),
            "H3" to ("H+ (Acidose Métabolique Sévère)" to "Optimiser la ventilation alvéolaire ; Bicarbonate de Sodium 1 mEq/kg IV si acidose métabolique sévère documentée ou surdosage en antidépresseurs tricycliques."),
            "H4" to ("Hypo- / Hyperkaliémie & Métabolique" to "Hyperkaliémie : Chlorure de Calcium 10% 10 mL (ou Gluconate 30 mL) IV direct + Insuline rapide 10 UI dans 50 mL G30% + Bicarbonate. Hypokaliémie : Chlorure de Potassium + MgSO₄ 2g IV."),
            "H5" to ("Hypothermie" to "Réchauffement externe et interne actif (perfusions tièdes à 38°C, couvertures chauffantes, assistance circulatoire ECMO si hypothermie sévère < 30°C)."),
            "T1" to ("Tension Pneumothorax (Pneumothorax Compressif)" to "Exsufflation immédiate à l'aiguille (2e EIC ligne médio-claviculaire ou 4e/5e EIC ligne axillaire antérieure) immédiatement suivie de la pose d'un drain thoracique."),
            "T2" to ("Tamponnade Cardiaque" to "Ponction péricardique évacuatrice d'urgence échoguidée (sous-xiphoïdienne) ou thoracotomie de réanimation."),
            "T3" to ("Toxiques / Surdosage Médicamenteux" to "Antidotes spécifiques : Naloxone (opioïdes), Émulsion lipidique 20% & Insuline euglycémique forte dose (bêta-bloquants / anticalciques), Digifab (digoxine), Bicarbonate molaire (tricycliques)."),
            "T4" to ("Thrombose Pulmonaire (Embolie Pulmonaire Massive)" to "Fibrinolyse systémique d'urgence (Altéplase 50 mg IV bolus en cours d'arrêt, répéter 50 mg à 15 min ; poursuivre la RCP pendant 60 à 90 minutes post-lyse)."),
            "T5" to ("Thrombose Coronaire (Infarctus du Myocarde / SCA ST+)" to "ECG 12 dérivations immédiat dès récupération d'activité circulatoire spontanée (RACS), coronarographie diagnostique et angioplastie primaire urgente, assistance circulatoire.")
        )

        reversibleCauses.forEach { (code, pair) ->
            val (name, action) = pair
            val isChecked = code in checkedReversibleCauses
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isChecked) checkedReversibleCauses.remove(code) else checkedReversibleCauses.add(code)
                    },
                color = if (isChecked) cardioColors.stableContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, if (isChecked) cardioColors.stable.copy(alpha = 0.45f) else cardioColors.cardBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = {
                            if (isChecked) checkedReversibleCauses.remove(code) else checkedReversibleCauses.add(code)
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$code • $name",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = if (isChecked) EmeraldOk else DeepNavy
                        )
                        Text(text = action, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    ToggleableClinicalListCard(
        badge = "POST-RACS",
        title = "Checklist de Stabilisation Immédiate Post-Arrêt Cardiaque (RACS / ROSC)",
        subtitle = "SpO₂ 92–98%, PAM ≥ 65 mmHg, ECG 12 Dérivations / Coro Urgente & Contrôle Ciblé de la Température",
        liveMetricBadge = "${checkedRoscSteps.size}/5 Validés",
        isMetricAlert = false,
        accentColor = EmeraldOk,
        expanded = isCprOpen("ROSC"),
        onToggle = { toggleCpr("ROSC") }
    ) {
        val roscItems = listOf(
            "Voies Aériennes & Oxygénation : Maintenir SpO₂ entre 92 et 98% (éviter l'hyperoxie délétère) et une normocapnie PaCO₂ 35–45 mmHg",
            "Hémodynamique : Maintenir PAS ≥ 90 mmHg et PAM ≥ 65 mmHg (Remplissage cristalloïde + Noradrénaline / Adrénaline PSE)",
            "ECG 12 Dérivations Immédiat : Coronarographie diagnostique et angioplastie primaire urgente si sus-décalage ST ou forte suspicion d'occlusion coronaire aiguë",
            "Contrôle Ciblé de la Température : Prévenir activement toute fièvre (> 37,7°C) pendant au moins 72h chez le patient comateux (cible normothermie ou 32–36°C)",
            "Examens Complémentaires : Gaz du sang artériel, Lactates sériques, Ionogramme (K+, Mg2+, Ca2+), Troponine ultrasensible, Radiographie pulmonaire au lit, Échocardiographie transthoracique"
        )
        roscItems.forEachIndexed { idx, item ->
            val key = "ROSC_$idx"
            val done = key in checkedRoscSteps
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (done) checkedRoscSteps.remove(key) else checkedRoscSteps.add(key) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = done,
                    onCheckedChange = { if (done) checkedRoscSteps.remove(key) else checkedRoscSteps.add(key) }
                )
                Text(
                    text = item,
                    fontSize = 14.sp,
                    fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                    color = if (done) EmeraldOk else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// =============================================================================================
// 2. SCORES DE CARDIOLOGIE & CRITÈRES DIAGNOSTIQUES (10)
//    (HEART, TIMI, TIMI STEMI, KILLIP/SCAI, H2FPEF, HFA-PEFF, LEE RCRI, QTc Bazett/Fridericia, Duke Modifié, Péricardite ESC)
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdditionalCardioScoresView(chart: PatientCompleteChart?) {
    val p = chart?.patient
    val latestLab = chart?.labResults?.maxByOrNull { it.collectedAtEpochMillis }
    val latestEcho = chart?.echoReports?.maxByOrNull { it.examDateEpochMillis }

    val allCardioIds = listOf("HEART", "TIMI", "TIMI_STEMI", "KILLIP_SCAI", "H2FPEF", "HFAPEFF", "LEE_RCRI", "QTC", "DUKE", "PERICARDITIS")
    val expandedIds = remember { mutableStateListOf<String>() }
    fun isOpen(id: String) = id in expandedIds
    fun toggle(id: String) {
        if (id in expandedIds) {
            expandedIds.remove(id)
        } else {
            expandedIds.clear()
            expandedIds.add(id)
        }
    }

    ScoreListHeaderBar(
        title = "Scores Cardiologie & Critères Diagnostiques (10)",
        subtitle = "Touchez n'importe quel score pour dérouler ou masquer son calculateur interactif",
        allExpanded = expandedIds.size == allCardioIds.size,
        onToggleAll = {
            if (expandedIds.size == allCardioIds.size) expandedIds.clear()
            else { expandedIds.clear(); expandedIds.addAll(allCardioIds) }
        }
    )

    // --- 1. Score HEART pour Douleur Thoracique ---
    var heartHistory by remember { mutableIntStateOf(1) }
    var heartEcg by remember { mutableIntStateOf(if (p?.stSegmentDeviationOnEcg == true) 2 else 1) }
    var heartAge by remember {
        val age = p?.age ?: 65
        mutableIntStateOf(if (age >= 65) 2 else if (age >= 45) 1 else 0)
    }
    var heartRiskFactors by remember {
        val rfCount = p?.comorbidities?.size ?: 2
        mutableIntStateOf(if (rfCount >= 3) 2 else if (rfCount >= 1) 1 else 0)
    }
    var heartTroponin by remember {
        val trop = latestLab?.hsTroponinNgL ?: 14f
        mutableIntStateOf(if (trop > 42f) 2 else if (trop > 14f) 1 else 0)
    }

    val heartTotal = heartHistory + heartEcg + heartAge + heartRiskFactors + heartTroponin
    val (heartCat, heartGuidance) = when (heartTotal) {
        in 0..3 -> "Faible Risque (0–3 pts • Risque MACE à 6 sem 0,9–1,7%)" to "Permet une sortie précoce après protocole 0h/1h ou 0h/3h de troponine us négatif."
        in 4..6 -> "Risque Intermédiaire (4–6 pts • Risque MACE à 6 sem 12–16,6%)" to "Hospitaliser pour surveillance télémétrique, cinétique troponine, échocardiographie et bilan d'ischémie invasif ou non invasif."
        else -> "Haut Risque (7–10 pts • Risque MACE à 6 sem 50–65%)" to "Forte probabilité de SCA : Débuter DAPT + Anticoagulation et planifier une coronarographie invasive précoce."
    }

    ToggleableClinicalListCard(
        badge = "CARDIO #1",
        title = "Score HEART pour Douleur Thoracique Aiguë (Risque MACE à 6 Semaines)",
        subtitle = "Histoire, ECG, Âge, Facteurs de risque & Troponine us (0–10 pts)",
        liveMetricBadge = "$heartTotal / 10 pts",
        isMetricAlert = heartTotal >= 4,
        accentColor = AlertCrimson,
        expanded = isOpen("HEART"),
        onToggle = { toggle("HEART") }
    ) {
        MultiChoiceCriterionRow("H — Histoire Clinique", listOf("Peu suspecte (0)", "Modérément suspecte (1)", "Hautement suspecte (2)"), heartHistory) { heartHistory = it }
        MultiChoiceCriterionRow("E — ECG", listOf("Normal (0)", "Troubles non spécifiques / BBG connu (1)", "Déviation ST significative (2)"), heartEcg) { heartEcg = it }
        MultiChoiceCriterionRow("A — Âge", listOf("< 45 ans (0)", "45–64 ans (1)", "≥ 65 ans (2)"), heartAge) { heartAge = it }
        MultiChoiceCriterionRow("R — Facteurs de Risque (HTA, Diabète, Tabac, Dyslipidémie, Obésité, ATCD fam)", listOf("Aucun (0)", "1–2 facteurs de risque (1)", "≥ 3 FDR ou Coronaropathie/AOMI/AVC avéré (2)"), heartRiskFactors) { heartRiskFactors = it }
        MultiChoiceCriterionRow("T — Troponine Ultrasensible", listOf("≤ Seuil normal (0)", "1–3× la limite normale (1)", "> 3× la limite normale (2)"), heartTroponin) { heartTroponin = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner("Score HEART : $heartTotal / 10 pts", heartCat, heartGuidance, heartTotal >= 4)
    }

    // --- 2. Score TIMI pour Angor Instable / NSTEMI ---
    var timiAge65 by remember { mutableStateOf((p?.age ?: 65) >= 65) }
    var timi3Rfs by remember { mutableStateOf((p?.comorbidities?.size ?: 0) >= 3) }
    var timiKnownCad by remember { mutableStateOf(true) }
    var timiAsa7d by remember { mutableStateOf(false) }
    var timiSevereAngina by remember { mutableStateOf(true) }
    var timiStDev by remember { mutableStateOf(p?.stSegmentDeviationOnEcg == true) }
    var timiElevatedMarker by remember { mutableStateOf((latestLab?.hsTroponinNgL ?: 0f) > 14f) }

    val timiScore = listOf(timiAge65, timi3Rfs, timiKnownCad, timiAsa7d, timiSevereAngina, timiStDev, timiElevatedMarker).count { it }
    val timiRiskPct = when (timiScore) {
        0, 1 -> "4,7%"; 2 -> "8,3%"; 3 -> "13,2%"; 4 -> "19,9%"; 5 -> "26,2%"; else -> "40,9%"
    }

    ToggleableClinicalListCard(
        badge = "CARDIO #2",
        title = "Score de Risque TIMI pour Angor Instable / NSTEMI",
        subtitle = "Risque d'évènement combiné à 14 jours (Décès, IDM ou revascularisation en urgence, 0–7 pts)",
        liveMetricBadge = "$timiScore / 7 ($timiRiskPct)",
        isMetricAlert = timiScore >= 3,
        accentColor = AccentBlue,
        expanded = isOpen("TIMI"),
        onToggle = { toggle("TIMI") }
    ) {
        ScoreToggleRow("Âge ≥ 65 ans", "+1", timiAge65) { timiAge65 = it }
        ScoreToggleRow("≥ 3 Facteurs de Risque Coronariens (HTA, Diabète, Tabac, Dyslipidémie, Hérédité)", "+1", timi3Rfs) { timi3Rfs = it }
        ScoreToggleRow("Coronaropathie documentée connue (sténose coronarienne antérieure ≥ 50%)", "+1", timiKnownCad) { timiKnownCad = it }
        ScoreToggleRow("Prise d'Aspirine dans les 7 derniers jours", "+1", timiAsa7d) { timiAsa7d = it }
        ScoreToggleRow("Angor sévère récent (≥ 2 épisodes au cours des dernières 24 heures)", "+1", timiSevereAngina) { timiSevereAngina = it }
        ScoreToggleRow("Sous/sus-décalage du segment ST ≥ 0,5 mm sur l'ECG d'admission", "+1", timiStDev) { timiStDev = it }
        ScoreToggleRow("Élévation des biomarqueurs myocardiques (Troponine us / CK-MB)", "+1", timiElevatedMarker) { timiElevatedMarker = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score TIMI : $timiScore / 7 pts",
            primaryClassification = "Risque d'évènement combiné à 14 jours : $timiRiskPct",
            clinicalGuidance = if (timiScore >= 3) "Risque TIMI Intermédiaire à Élevé (≥ 3) : Indication d'une stratégie invasive précoce par coronarographie, double antiagrégation plaquettaire renforcée et anticoagulation parentérale." else "Risque TIMI Faible (0–2) : Poursuivre le monitorage des troponines et de l'ECG.",
            isHighRisk = timiScore >= 3
        )
    }

    // --- 3. Score H2FPEF pour HFpEF ---
    var h2HeavyBmiOver30 by remember { mutableStateOf(false) }
    var h2Hypertensive2Meds by remember { mutableStateOf(p?.comorbidities?.contains(Comorbidity.HYPERTENSION) == true) }
    var h2AtrialFib by remember { mutableStateOf(p?.primaryDiagnoses?.contains(PrimaryCardiologyDiagnosis.AF_RVR) == true) }
    var h2PaspOver35 by remember { mutableStateOf((latestEcho?.estimatedPaspMmHg ?: 30f) > 35f) }
    var h2ElderOver60 by remember { mutableStateOf((p?.age ?: 65) > 60) }
    var h2EePrimeOver9 by remember { mutableStateOf((latestEcho?.eePrimeAverage ?: 12f) > 9f) }

    val h2fpefScore = (if (h2HeavyBmiOver30) 2 else 0) +
        (if (h2Hypertensive2Meds) 1 else 0) +
        (if (h2AtrialFib) 3 else 0) +
        (if (h2PaspOver35) 1 else 0) +
        (if (h2ElderOver60) 1 else 0) +
        (if (h2EePrimeOver9) 1 else 0)

    val h2Probability = when (h2fpefScore) {
        0, 1 -> "Faible Probabilité d'HFpEF (< 25%) — Rechercher une étiologie non cardiaque à la dyspnée"
        in 2..5 -> "Probabilité Intermédiaire d'HFpEF (40–80%) — Envisager une écho d'effort diastolique ou un cathétérisme droit"
        else -> "Forte Probabilité — HFpEF CONFIRMÉE (Probabilité ≥ 90% ; Score 6–9)"
    }

    ToggleableClinicalListCard(
        badge = "CARDIO #3",
        title = "Score H₂FPEF — Insuffisance Cardiaque à FE Préservée (HFpEF)",
        subtitle = "Poids/IMC >30, HTA ≥2 ttt, Fibrillation Atriale, PAPs >35, Âge >60 & E/e' >9 (0–9 pts)",
        liveMetricBadge = "$h2fpefScore / 9 pts",
        isMetricAlert = h2fpefScore >= 6,
        accentColor = NephroTeal,
        expanded = isOpen("H2FPEF"),
        onToggle = { toggle("H2FPEF") }
    ) {
        ScoreToggleRow("H₂ — Heavy : Indice de Masse Corporelle (IMC) > 30 kg/m²", "+2", h2HeavyBmiOver30) { h2HeavyBmiOver30 = it }
        ScoreToggleRow("H — Hypertensive : Traité par ≥ 2 médicaments antihypertenseurs", "+1", h2Hypertensive2Meds) { h2Hypertensive2Meds = it }
        ScoreToggleRow("F — Fibrillation Atriale (paroxystique ou permanente)", "+3", h2AtrialFib) { h2AtrialFib = it }
        ScoreToggleRow("P — Pulmonary HTN : PAPs Doppler Échocardiographique > 35 mmHg", "+1", h2PaspOver35) { h2PaspOver35 = it }
        ScoreToggleRow("E — Elder : Âge > 60 ans", "+1", h2ElderOver60) { h2ElderOver60 = it }
        ScoreToggleRow("F — Filling Pressure : Rapport Doppler Tissulaire E/e' > 9", "+1", h2EePrimeOver9) { h2EePrimeOver9 = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score H₂FPEF : $h2fpefScore / 9 pts",
            primaryClassification = h2Probability,
            clinicalGuidance = "Traitement modificateur de la maladie de 1re ligne en cas d'HFpEF confirmée : Inhibiteur SGLT2 (Dapagliflozine 10 mg/j ou Empagliflozine 10 mg/j) + diurétiques de l'anse pour la congestion + ARM (Finérénone / Spironolactone).",
            isHighRisk = h2fpefScore >= 6
        )
    }

    // --- 4. Intervalle QT Corrigé (QTc — Bazett & Fridericia) ---
    var qtMsText by remember { mutableStateOf("440") }
    var qtHrText by remember { mutableStateOf((p?.admissionHeartRateBpm ?: 75).toString()) }
    val qtMs = qtMsText.toFloatOrNull() ?: 440f
    val qtHr = (qtHrText.toFloatOrNull() ?: 75f).coerceAtLeast(25f)
    val rrSec = 60f / qtHr
    val qtcBazett = (qtMs / sqrt(rrSec.toDouble())).roundToInt()
    val qtcFridericia = (qtMs / cbrt(rrSec.toDouble())).roundToInt()

    ToggleableClinicalListCard(
        badge = "CARDIO #4",
        title = "Intervalle QT Corrigé (QTc — Bazett & Fridericia) & Risque de Torsades",
        subtitle = "Calcul instantané du QTc selon Bazett et Fridericia avec seuil d'alerte de Torsades de Pointes",
        liveMetricBadge = "QTc $qtcFridericia ms",
        isMetricAlert = qtcBazett >= 470 || qtcFridericia >= 470,
        accentColor = EchoViolet,
        expanded = isOpen("QTC"),
        onToggle = { toggle("QTC") }
    ) {
        FlowRow(maxItemsInEachRow = 2, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qtMsText,
                onValueChange = { qtMsText = it },
                label = { Text("QT mesuré (ms)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = qtHrText,
                onValueChange = { qtHrText = it },
                label = { Text("Fréquence Cardiaque (bpm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        ScoreSummaryBanner(
            scoreTitle = "QTc Bazett : $qtcBazett ms  |  QTc Fridericia : $qtcFridericia ms",
            primaryClassification = when {
                qtcFridericia >= 500 || qtcBazett >= 500 -> "ALLONGEMENT CRITIQUE DU QTc (≥ 500 ms) — Haut Risque de Torsades de Pointes !"
                qtcFridericia >= 460 || qtcBazett >= 460 -> "QTc Allongé (460–499 ms) — Surveillance étroite & correction des électrolytes"
                else -> "Intervalle QTc Normal (< 450 ms chez l'homme, < 460 ms chez la femme)"
            },
            clinicalGuidance = "Remarque : La formule de Fridericia (QT / RR^1/3) est plus précise que Bazett lorsque la FC > 90 bpm ou < 50 bpm. Si QTc ≥ 500 ms : Suspendre les médicaments allongeant le QT (Sotalol, Amiodarone, Flécaïnide, Macrolides, Quinolones) et maintenir K+ > 4,5 mmol/L et Mg2+ > 2,0 mg/dL.",
            isHighRisk = qtcBazett >= 470 || qtcFridericia >= 470
        )
    }

    // --- 5. Critères de Duke Modifiés pour Endocardite Infectieuse ---
    var dukeMajorBlood by remember { mutableStateOf(false) }
    var dukeMajorEcho by remember { mutableStateOf(latestEcho?.vegetationDetected == true) }
    var dukeMinorPredisposition by remember { mutableStateOf(false) }
    var dukeMinorFever by remember { mutableStateOf(false) }
    var dukeMinorVascular by remember { mutableStateOf(false) }
    var dukeMinorImmunologic by remember { mutableStateOf(false) }
    var dukeMinorMicro by remember { mutableStateOf(false) }

    val majorCount = (if (dukeMajorBlood) 1 else 0) + (if (dukeMajorEcho) 1 else 0)
    val minorCount = listOf(dukeMinorPredisposition, dukeMinorFever, dukeMinorVascular, dukeMinorImmunologic, dukeMinorMicro).count { it }

    val (dukeVerdict, dukeHigh) = when {
        majorCount == 2 || (majorCount == 1 && minorCount >= 3) || minorCount == 5 ->
            "Endocardite Infectieuse CERTAINE (Cliniquement confirmée)" to true
        (majorCount == 1 && minorCount in 1..2) || minorCount in 3..4 ->
            "Endocardite Infectieuse POSSIBLE — Réaliser ETO / Scanner cardiaque / TEP-TDM & répéter hémocultures" to true
        else ->
            "Critères non réunis pour EI Certaine/Possible ($majorCount Majeur(s), $minorCount Mineur(s))" to false
    }

    ToggleableClinicalListCard(
        badge = "CARDIO #5",
        title = "Critères de Duke Modifiés — Endocardite Infectieuse (EI)",
        subtitle = "2 Critères Majeurs & 5 Mineurs pour le diagnostic d'Endocardite Certaine ou Possible",
        liveMetricBadge = "${majorCount} Maj / ${minorCount} Min",
        isMetricAlert = dukeHigh,
        accentColor = EchoViolet,
        expanded = isOpen("DUKE"),
        onToggle = { toggle("DUKE") }
    ) {
        Text("CRITÈRES MAJEURS", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EchoViolet)
        ScoreToggleRow("1. Hémocultures Positives pour EI (Micro-organismes typiques dans ≥ 2 hémocultures distinctes : S. viridans, S. aureus, HACEK, Enterococcus ou Coxiella burnetii)", "Majeur", dukeMajorBlood) { dukeMajorBlood = it }
        ScoreToggleRow("2. Atteinte Endocardique à l'Échocardiographie (Végétation ETT/ETO, abcès péri-valvulaire, pseudo-anévrisme, déhiscence prothétique récente ou fuite valvulaire néoformée)", "Majeur", dukeMajorEcho) { dukeMajorEcho = it }

        Text("CRITÈRES MINEURS", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EchoViolet)
        ScoreToggleRow("1. Cardiopathie prédisposante (prothèse valvulaire, cardiopathie congénitale) OU toxicomanie IV", "Mineur", dukeMinorPredisposition) { dukeMinorPredisposition = it }
        ScoreToggleRow("2. Fièvre (Température ≥ 38,0°C)", "Mineur", dukeMinorFever) { dukeMinorFever = it }
        ScoreToggleRow("3. Phénomènes vasculaires (embolies artérielles septiques, infarctus pulmonaires septiques, anévrisme mycotique, hémorragies conjonctivales, lésions de Janeway)", "Mineur", dukeMinorVascular) { dukeMinorVascular = it }
        ScoreToggleRow("4. Phénomènes immunologiques (glomérulonéphrite, nodosités d'Osler, taches de Roth, facteur rhumatoïde)", "Mineur", dukeMinorImmunologic) { dukeMinorImmunologic = it }
        ScoreToggleRow("5. Preuve microbiologique (hémoculture positive ne répondant pas à la définition d'un critère majeur)", "Mineur", dukeMinorMicro) { dukeMinorMicro = it }

        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner("Critères de Duke : $majorCount Majeur(s) • $minorCount Mineur(s)", dukeVerdict, "EI Certaine = 2 Majeurs OU (1 Majeur + 3 Mineurs) OU 5 Mineurs. EI Possible = (1 Majeur + 1–2 Mineurs) OU 3 Mineurs.", dukeHigh)
    }

    // --- 6. Critères Diagnostiques ESC de Péricardite Aiguë ---
    var periChestPain by remember { mutableStateOf(p?.primaryDiagnoses?.contains(PrimaryCardiologyDiagnosis.PERICARDITIS) == true) }
    var periFrictionRub by remember { mutableStateOf(false) }
    var periEcgChanges by remember { mutableStateOf(false) }
    var periEffusion by remember { mutableStateOf((latestEcho?.pericardialEffusionSizeMm ?: 0f) > 0f) }

    val periCount = listOf(periChestPain, periFrictionRub, periEcgChanges, periEffusion).count { it }

    ToggleableClinicalListCard(
        badge = "CARDIO #6",
        title = "Critères Diagnostiques ESC de Péricardite Aiguë",
        subtitle = "Douleur Thoracique, Frottement Péricardique, Sus-décalage ST diffus / Sous-décalage PR & Épanchement",
        liveMetricBadge = "$periCount / 4 Remplis",
        isMetricAlert = periCount >= 2,
        accentColor = NephroTeal,
        expanded = isOpen("PERICARDITIS"),
        onToggle = { toggle("PERICARDITIS") }
    ) {
        ScoreToggleRow("1. Douleur thoracique péricarditique (aiguë, pleurétique, calmée par l'antéflexion du buste)", "1 sur 4", periChestPain) { periChestPain = it }
        ScoreToggleRow("2. Frottement péricardique typique à l'auscultation cardiaque", "2 sur 4", periFrictionRub) { periFrictionRub = it }
        ScoreToggleRow("3. Modifications ECG évocatrices (sus-décalage ST diffus concave vers le haut OU sous-décalage du segment PR)", "3 sur 4", periEcgChanges) { periEcgChanges = it }
        ScoreToggleRow("4. Épanchement péricardique (nouveau ou majoré à l'échocardiographie)", "4 sur 4", periEffusion) { periEffusion = it }

        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Critères de Péricardite Remplis : $periCount / 4",
            primaryClassification = if (periCount >= 2) "Péricardite Aiguë CONFIRMÉE (≥ 2 critères sur 4)" else "Critères non réunis (< 2 critères sur 4)",
            clinicalGuidance = "Traitement de 1re ligne : Aspirine (750–1000 mg toutes les 8h) ou Ibuprofène (600 mg toutes les 8h) + Colchicine (0,5 mg 1×/j si < 70 kg ou 0,5 mg 2×/j si ≥ 70 kg pendant 3 mois).",
            isHighRisk = periCount >= 2
        )
    }

    // --- 7. Score TIMI pour STEMI (Mortalité à 30 Jours, 0–14 pts) ---
    var stemiAgeCat by remember {
        val age = p?.age ?: 65
        mutableIntStateOf(if (age >= 75) 2 else if (age >= 65) 1 else 0)
    }
    var stemiDmHtnAngina by remember {
        mutableStateOf(
            p?.comorbidities?.contains(Comorbidity.T2DM) == true ||
                p?.comorbidities?.contains(Comorbidity.HYPERTENSION) == true
        )
    }
    var stemiSbpUnder100 by remember { mutableStateOf((p?.admissionSystolicBpMmHg ?: 120) < 100) }
    var stemiHrOver100 by remember { mutableStateOf((p?.admissionHeartRateBpm ?: 80) > 100) }
    var stemiKillip2to4 by remember { mutableStateOf(p?.nyhaClass == NyhaClass.CLASS_III || p?.nyhaClass == NyhaClass.CLASS_IV) }
    var stemiWeightUnder67 by remember { mutableStateOf((p?.weightKg ?: 75f) < 67f) }
    var stemiAnteriorOrLbbb by remember { mutableStateOf(p?.stSegmentDeviationOnEcg == true) }
    var stemiTimeOver4h by remember { mutableStateOf(false) }

    val stemiAgePts = when (stemiAgeCat) { 2 -> 3; 1 -> 2; else -> 0 }
    val timiStemiPts = stemiAgePts +
        (if (stemiDmHtnAngina) 1 else 0) +
        (if (stemiSbpUnder100) 3 else 0) +
        (if (stemiHrOver100) 2 else 0) +
        (if (stemiKillip2to4) 2 else 0) +
        (if (stemiWeightUnder67) 1 else 0) +
        (if (stemiAnteriorOrLbbb) 1 else 0) +
        (if (stemiTimeOver4h) 1 else 0)

    val stemiMortality30d = when (timiStemiPts) {
        0 -> "0,8%"; 1 -> "1,6%"; 2 -> "2,2%"; 3 -> "4,4%"; 4 -> "7,3%"
        5 -> "12,4%"; 6 -> "16,1%"; 7 -> "23,4%"; 8 -> "26,8%"; else -> "35,9%"
    }

    ToggleableClinicalListCard(
        badge = "CARDIO #7",
        title = "Score de Risque TIMI pour STEMI (Mortalité à 30 Jours)",
        subtitle = "Âge, Diabète/HTA/Angor, PAS <100, FC >100, Killip II–IV, Poids <67kg, Sus-décalage antérieur/BBG, Délai >4h (0–14 pts)",
        liveMetricBadge = "$timiStemiPts / 14 ($stemiMortality30d)",
        isMetricAlert = timiStemiPts >= 4,
        accentColor = AlertCrimson,
        expanded = isOpen("TIMI_STEMI"),
        onToggle = { toggle("TIMI_STEMI") }
    ) {
        MultiChoiceCriterionRow("Catégorie d'Âge", listOf("< 65 ans (0)", "65–74 ans (+2)", "≥ 75 ans (+3)"), stemiAgeCat) { stemiAgeCat = it }
        ScoreToggleRow("Antécédent de Diabète, Hypertension Artérielle OU Angor", "+1", stemiDmHtnAngina) { stemiDmHtnAngina = it }
        ScoreToggleRow("Pression Artérielle Systolique < 100 mmHg", "+3", stemiSbpUnder100) { stemiSbpUnder100 = it }
        ScoreToggleRow("Fréquence Cardiaque > 100 bpm", "+2", stemiHrOver100) { stemiHrOver100 = it }
        ScoreToggleRow("Classe Killip II–IV (râles crépitants, galop B3, œdème pulmonaire ou choc cardiogénique)", "+2", stemiKillip2to4) { stemiKillip2to4 = it }
        ScoreToggleRow("Poids corporel < 67 kg", "+1", stemiWeightUnder67) { stemiWeightUnder67 = it }
        ScoreToggleRow("Sus-décalage ST antérieur OU Bloc de Branche Gauche (BBG)", "+1", stemiAnteriorOrLbbb) { stemiAnteriorOrLbbb = it }
        ScoreToggleRow("Délai de reperfusion > 4 heures", "+1", stemiTimeOver4h) { stemiTimeOver4h = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score TIMI STEMI : $timiStemiPts / 14 pts (Mortalité à 30 jours : $stemiMortality30d)",
            primaryClassification = if (timiStemiPts >= 5) "STEMI de Haut Risque (≥ 5 pts • Mortalité à 30j $stemiMortality30d)" else "Risque STEMI Faible à Intermédiaire (< 5 pts • Mortalité à 30j $stemiMortality30d)",
            clinicalGuidance = "Angioplastie primaire immédiate (délai porte-ballon < 60–90 min) ; DAPT (Aspirine + Ticagrélor ou Prasugrel) + HNF ; ETT immédiate pour fraction d'éjection et dépistage des complications mécaniques si Killip ≥ II.",
            isHighRisk = timiStemiPts >= 4
        )
    }

    // --- 8. Classification de Killip, Forrester & Stades de Choc SCAI (A–E) ---
    var killipIdx by remember { mutableIntStateOf(0) }
    var scaiIdx by remember { mutableIntStateOf(0) }

    val killipDesc = listOf(
        "Killip I — Aucun signe clinique d'insuffisance cardiaque (Mortalité ~6%)",
        "Killip II — Râles crépitants dans < 50% des champs pulmonaires, galop B3, turgescence jugulaire (Mortalité ~17%)",
        "Killip III — Œdème Aigu du Poumon (OAP) franc ; crépitants > 50% des champs pulmonaires (Mortalité ~38%)",
        "Killip IV — Choc Cardiogénique : PAS < 90 mmHg, index cardiaque < 2,2 L/min/m², lactates > 2,0 (Mortalité 60–80%)"
    )
    val scaiDesc = listOf(
        "Stade SCAI A (À Risque) — IDM étendu ou insuffisance cardiaque aiguë sans hypotension ni hypoperfusion",
        "Stade SCAI B (Débutant / Pré-choc) — Hypotension relative (PAS < 90 ou FC > 100) SANS hypoperfusion (lactate normal)",
        "Stade SCAI C (Choc Cardiogénique Classique) — Hypoperfusion (Lactate ≥ 2, oligurie, marbrures) nécessitant 1 inotrope/vasopresseur ou assistance mécanique",
        "Stade SCAI D (Détérioration) — Échec de réponse au traitement initial après > 30 min ; escalade vasopressive ou nécessité d'assistance circulatoire",
        "Stade SCAI E (Extrême) — Collapsus circulatoire réfractaire, arrêt cardiaque ou réanimation / ECMO-VA en cours"
    )

    ToggleableClinicalListCard(
        badge = "CARDIO #8",
        title = "Classification de Killip & Stades de Choc SCAI (Stades A à E)",
        subtitle = "Sévérité de l'Insuffisance Cardiaque dans l'IDM Aigu & Phénotypage Hémodynamique du Choc SCAI",
        liveMetricBadge = "Killip ${killipIdx + 1} • SCAI ${'A' + scaiIdx}",
        isMetricAlert = killipIdx >= 2 || scaiIdx >= 2,
        accentColor = AlertCrimson,
        expanded = isOpen("KILLIP_SCAI"),
        onToggle = { toggle("KILLIP_SCAI") }
    ) {
        MultiChoiceCriterionRow("Classification de Killip (Infarctus Aigu)", listOf("Killip I", "Killip II", "Killip III (OAP)", "Killip IV (Choc)"), killipIdx) { killipIdx = it }
        MultiChoiceCriterionRow("Stade de Choc Cardiogénique SCAI", listOf("Stade A (À risque)", "Stade B (Pré-choc)", "Stade C (Choc franc)", "Stade D (Détérioration)", "Stade E (Extrême)"), scaiIdx) { scaiIdx = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Classe Killip ${killipIdx + 1}  |  Stade SCAI ${'A' + scaiIdx}",
            primaryClassification = killipDesc[killipIdx],
            clinicalGuidance = "${scaiDesc[scaiIdx]}\n• Prise en charge : En stade SCAI C–E, réaliser angioplastie primaire de l'artère coupable seule en urgence (essai CULPRIT-SHOCK), utiliser la Noradrénaline comme vasopresseur de 1re ligne + Dobutamine pour l'inotropisme, doser les lactates artériels toutes les 2 à 4h, et évaluer précocement l'assistance circulatoire mécanique (Impella / ECMO-VA).",
            isHighRisk = killipIdx >= 2 || scaiIdx >= 2
        )
    }

    // --- 9. Score HFA-PEFF (Algorithme ESC de l'HFpEF) ---
    var peffFunc by remember { mutableIntStateOf(if ((latestEcho?.eePrimeAverage ?: 12f) >= 15f) 2 else 1) }
    var peffMorph by remember { mutableIntStateOf(if ((latestEcho?.laviMlM2 ?: 36f) > 34f) 2 else 1) }
    var peffBio by remember { mutableIntStateOf(if ((latestLab?.ntProBnpPgMl ?: 400f) > 220f) 2 else 1) }
    val hfaPeffTotal = peffFunc + peffMorph + peffBio

    ToggleableClinicalListCard(
        badge = "CARDIO #9",
        title = "Score HFA-PEFF — Algorithme Diagnostique ESC pour HFpEF (0–6 pts)",
        subtitle = "Étape 2(E) Échocardiographie & Peptides Natriurétiques (Domaines Fonctionnel, Morphologique et Biomarqueurs)",
        liveMetricBadge = "$hfaPeffTotal / 6 pts",
        isMetricAlert = hfaPeffTotal >= 5,
        accentColor = NephroTeal,
        expanded = isOpen("HFAPEFF"),
        onToggle = { toggle("HFAPEFF") }
    ) {
        MultiChoiceCriterionRow(
            "1. Domaine Fonctionnel (e', E/e', Vmax IT, GLS)",
            listOf("Normal (0)", "Mineur : E/e' 9–14 ou GLS <16% (+1)", "Majeur : e' septal <7, e' lat <10, E/e' moy ≥15, ou IT >2,8 m/s (+2)"),
            peffFunc
        ) { peffFunc = it }
        MultiChoiceCriterionRow(
            "2. Domaine Morphologique (LAVI, LVMI, RWT)",
            listOf("Normal (0)", "Mineur : LAVI 29–34 mL/m² ou RWT >0,42 (+1)", "Majeur : LAVI >34 mL/m² (>40 en FA) ou LVMI ≥149/122 g/m² (+2)"),
            peffMorph
        ) { peffMorph = it }
        MultiChoiceCriterionRow(
            "3. Domaine Biomarqueurs (NT-proBNP / BNP en Rythme Sinusal vs FA)",
            listOf("Normal (0)", "Mineur : Sinusal NT-proBNP 125–220 (FA 365–660) pg/mL (+1)", "Majeur : Sinusal NT-proBNP >220 (FA >660) pg/mL (+2)"),
            peffBio
        ) { peffBio = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score Total HFA-PEFF : $hfaPeffTotal / 6 pts",
            primaryClassification = when {
                hfaPeffTotal >= 5 -> "HFpEF CONFIRMÉE (≥ 5 pts) — Diagnostic Positif Certain"
                hfaPeffTotal in 2..4 -> "HFA-PEFF INTERMÉDIAIRE (2–4 pts) — Passer à l'Étape 3 (Écho d'effort diastolique ou Cathétérisme Droit invasif)"
                else -> "HFpEF Improbable (0–1 pt) — Rechercher des diagnostics différentiels non cardiaques"
            },
            clinicalGuidance = "Étape 4 (Bilan Étiologique) : Dès confirmation de l'HFpEF, rechercher les formes spécifiques traitables incluant l'Amylose Cardiaque à Transthyrétine ATTR (scintigraphie osseuse au 99mTc-DPD/HMDP + immunofixation sang/urines), la maladie de Fabry, la sarcoïdose et la péricardite constrictive.",
            isHighRisk = hfaPeffTotal >= 5
        )
    }

    // --- 10. Index de Risque Cardiaque Révisé de Lee (RCRI) ---
    var rcriHighRiskSurg by remember { mutableStateOf(false) }
    var rcriIhd by remember { mutableStateOf(p?.primaryDiagnoses?.contains(PrimaryCardiologyDiagnosis.NSTEMI) == true || p?.primaryDiagnoses?.contains(PrimaryCardiologyDiagnosis.STEMI) == true) }
    var rcriChf by remember { mutableStateOf(p?.comorbidities?.contains(Comorbidity.HEART_FAILURE) == true) }
    var rcriCerebrovascular by remember { mutableStateOf(false) }
    var rcriInsulinDm by remember { mutableStateOf(p?.comorbidities?.contains(Comorbidity.T2DM) == true) }
    var rcriCrOver2 by remember { mutableStateOf((latestLab?.serumCreatinineMgDl ?: 1.0f) > 2.0f) }

    val rcriPts = listOf(rcriHighRiskSurg, rcriIhd, rcriChf, rcriCerebrovascular, rcriInsulinDm, rcriCrOver2).count { it }
    val rcriMacePct = when (rcriPts) {
        0 -> "3,9% (Très Faible Risque)"
        1 -> "6,0% (Faible Risque)"
        2 -> "10,1% (Risque Élevé)"
        else -> "15,0% (Risque MACE Périopératoire Très Élevé)"
    }

    ToggleableClinicalListCard(
        badge = "CARDIO #10",
        title = "Index de Risque Cardiaque Révisé de Lee (RCRI) — Chirurgie Non Cardiaque",
        subtitle = "Consultation Périopératoire ESC / ACC : Risque à 30 jours d'Infarctus, OAP, FV/Arrêt Cardiaque ou BAV Complet",
        liveMetricBadge = "RCRI $rcriPts / 6",
        isMetricAlert = rcriPts >= 2,
        accentColor = DeepNavy,
        expanded = isOpen("LEE_RCRI"),
        onToggle = { toggle("LEE_RCRI") }
    ) {
        ScoreToggleRow("1. Chirurgie vasculaire supra-inguinale, intrapéritonéale ou intrathoracique", "+1", rcriHighRiskSurg) { rcriHighRiskSurg = it }
        ScoreToggleRow("2. Antécédent de cardiopathie ischémique (antécédent d'IDM, test d'ischémie positif, onde Q ou dérivés nitrés)", "+1", rcriIhd) { rcriIhd = it }
        ScoreToggleRow("3. Antécédent d'insuffisance cardiaque congestive (IC clinique, OAP, B3 ou FE < 40%)", "+1", rcriChf) { rcriChf = it }
        ScoreToggleRow("4. Antécédent d'affection cérébrovasculaire (AVC ischémique ou AIT antérieur)", "+1", rcriCerebrovascular) { rcriCerebrovascular = it }
        ScoreToggleRow("5. Diabète traité par Insuline en préopératoire", "+1", rcriInsulinDm) { rcriInsulinDm = it }
        ScoreToggleRow("6. Créatininémie préopératoire > 2,0 mg/dL (> 177 µmol/L)", "+1", rcriCrOver2) { rcriCrOver2 = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score RCRI de Lee : $rcriPts / 6 pts (Risque MACE à 30 jours : $rcriMacePct)",
            primaryClassification = if (rcriPts >= 2) "Risque Cardiaque Périopératoire Élevé (RCRI ≥ 2 • MACE $rcriMacePct)" else "Risque Cardiaque Périopératoire Faible (RCRI 0–1 • MACE $rcriMacePct)",
            clinicalGuidance = "Recommandations ESC 2022 Chirurgie Non Cardiaque : Si RCRI ≥ 1 ou âge ≥ 65 ans pour chirurgie à risque intermédiaire/élevé, doser la troponine us en pré-op et à 24h/48h post-op (surveillance d'IDM périopératoire) + NT-proBNP, évaluer la capacité fonctionnelle (≥ 4 METs / monter 2 étages), poursuivre les Bêta-bloquants et Statines chroniques, et suspendre les iSGLT2 3 à 4 jours avant l'intervention pour prévenir l'acidocétose euglycémique.",
            isHighRisk = rcriPts >= 2
        )
    }
}

// =============================================================================================
// 3. SCORES DE NÉPHROLOGIE, IRA, ACIDO-BASIQUE & DYSNATRÉMIES (5)
//    (KDIGO IRA, Mehran Produit de Contraste, FENa / FEUrée, Trou Anionique / Delta-Delta, Natrémie Corrigée / Eau Libre)
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NephrologyScoresView(chart: PatientCompleteChart?) {
    val sortedLabs = chart?.labResults?.sortedBy { it.collectedAtEpochMillis }.orEmpty()
    val earliestCr = sortedLabs.firstOrNull()?.serumCreatinineMgDl ?: 1.0f
    val latestCr = sortedLabs.lastOrNull()?.serumCreatinineMgDl ?: 1.4f

    val allNephroIds = listOf("KDIGO", "MEHRAN", "FENA", "ANION_GAP", "CORRECTED_NA")
    val expandedIds = remember { mutableStateListOf<String>() }
    fun isOpen(id: String) = id in expandedIds
    fun toggle(id: String) {
        if (id in expandedIds) {
            expandedIds.remove(id)
        } else {
            expandedIds.clear()
            expandedIds.add(id)
        }
    }

    ScoreListHeaderBar(
        title = "Scores Néphrologie, IRA, Équilibre Acido-Basique & Natrémie (5)",
        subtitle = "Touchez n'importe quel score pour dérouler ou masquer son calculateur interactif",
        allExpanded = expandedIds.size == allNephroIds.size,
        onToggleAll = {
            if (expandedIds.size == allNephroIds.size) expandedIds.clear()
            else { expandedIds.clear(); expandedIds.addAll(allNephroIds) }
        }
    )

    // --- 1. Stadification KDIGO de l'Insuffisance Rénale Aiguë & Syndrome Cardio-Rénal ---
    var baselineCrText by remember { mutableStateOf(earliestCr.toString()) }
    var currentCrText by remember { mutableStateOf(latestCr.toString()) }
    var onRrtOrAnuria by remember { mutableStateOf(false) }

    val baseCr = (baselineCrText.toFloatOrNull() ?: 1.0f).coerceAtLeast(0.2f)
    val currCr = currentCrText.toFloatOrNull() ?: 1.0f
    val ratio = currCr / baseCr
    val delta = currCr - baseCr

    val (kdigoStage, kdigoBadge, kdigoHigh) = when {
        onRrtOrAnuria || ratio >= 3.0f || currCr >= 4.0f ->
            Triple("IRA KDIGO STADE 3 (Créat ≥ 3,0× la valeur de base OU Créat ≥ 4,0 mg/dL OU Épuration / Anurie)", "IRA Stade 3", true)
        ratio >= 2.0f ->
            Triple("IRA KDIGO STADE 2 (Créat 2,0–2,9× la valeur de base)", "IRA Stade 2", true)
        ratio >= 1.5f || delta >= 0.3f ->
            Triple("IRA KDIGO STADE 1 (Créat 1,5–1,9× la valeur de base OU élévation ≥ 0,3 mg/dL en 48h)", "IRA Stade 1", true)
        else ->
            Triple("Pas d'Insuffisance Rénale Aiguë (Ratio Créat ${"%.2f".format(ratio)}×, Δ ${"%.2f".format(delta)} mg/dL)", "Pas d'IRA", false)
    }

    ToggleableClinicalListCard(
        badge = "NÉPHRO #1",
        title = "Stadification KDIGO de l'IRA & Guide du Syndrome Cardio-Rénal",
        subtitle = "Ratio Créatinine Actuelle / Basale, Stades 1–3 KDIGO & Conduite de la Déplétion Diurétique",
        liveMetricBadge = kdigoBadge,
        isMetricAlert = kdigoHigh,
        accentColor = NephroTeal,
        expanded = isOpen("KDIGO"),
        onToggle = { toggle("KDIGO") }
    ) {
        FlowRow(maxItemsInEachRow = 2, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = baselineCrText,
                onValueChange = { baselineCrText = it },
                label = { Text("Créatinine de Base (mg/dL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = currentCrText,
                onValueChange = { currentCrText = it },
                label = { Text("Créatinine Actuelle (mg/dL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        ScoreToggleRow("Recours à l'Épuration Extrarénale (EER) OU Anurie ≥ 12 heures", "Stade 3", onRrtOrAnuria) { onRrtOrAnuria = it }

        ScoreSummaryBanner(
            scoreTitle = "Ratio Créatinine : ${"%.2f".format(ratio)}×  |  Δ Créat : +${"%.2f".format(delta)} mg/dL",
            primaryClassification = kdigoStage,
            clinicalGuidance = "Point Clé Cardio-Rénal (ESC HF Guidelines) : Lors de la déplétion hydrosodée active par diurétiques de l'anse IV dans l'IC décompensée, une hausse transitoire de la créatinine jusqu'à +0,3–0,5 mg/dL (+25–30%) accompagnée d'une bonne diurèse et d'une hémoconcentration ('pseudo-dégradation rénale') est associée à une MEILLEURE survie — ne PAS arrêter prématurément les diurétiques ni les bloqueurs du SRAA / iSGLT2 sauf en cas de véritable hypoperfusion périphérique, d'hyperkaliémie sévère (K+ > 5,5) ou d'IRA Stade 2–3 avérée.",
            isHighRisk = kdigoHigh
        )
    }

    // --- 2. Score de Mehran pour Néphropathie de Contraste ---
    val p = chart?.patient
    var mehranHypotension by remember { mutableStateOf((p?.admissionSystolicBpMmHg ?: 120) < 80) }
    var mehranIabp by remember { mutableStateOf(false) }
    var mehranChf by remember { mutableStateOf(p?.nyhaClass == NyhaClass.CLASS_III || p?.nyhaClass == NyhaClass.CLASS_IV) }
    var mehranAgeOver75 by remember { mutableStateOf((p?.age ?: 65) > 75) }
    var mehranAnemia by remember { mutableStateOf((sortedLabs.lastOrNull()?.hemoglobinGDl ?: 13.5f) < 12f) }
    var mehranDiabetes by remember { mutableStateOf(p?.comorbidities?.contains(Comorbidity.T2DM) == true) }
    var contrastVolumeMlText by remember { mutableStateOf("150") }

    val contrastPts = ((contrastVolumeMlText.toIntOrNull() ?: 100) / 100).coerceAtLeast(1)
    val latestEgfr = sortedLabs.lastOrNull()?.calculatedEgfrMlMin ?: 65f
    val renalPts = when {
        latestEgfr < 20f -> 6
        latestEgfr < 40f -> 4
        latestEgfr < 60f -> 2
        else -> 0
    }

    val mehranTotal = (if (mehranHypotension) 5 else 0) +
        (if (mehranIabp) 5 else 0) +
        (if (mehranChf) 5 else 0) +
        (if (mehranAgeOver75) 4 else 0) +
        (if (mehranAnemia) 3 else 0) +
        (if (mehranDiabetes) 3 else 0) +
        contrastPts + renalPts

    val (mehranRiskCat, mehranDialysisRisk) = when {
        mehranTotal <= 5 -> "Faible Risque (≤ 5 pts) : Risque d'IRA 7,5%" to "Risque de dialyse 0,04%"
        mehranTotal in 6..10 -> "Risque Modéré (6–10 pts) : Risque d'IRA 14,0%" to "Risque de dialyse 0,12%"
        mehranTotal in 11..15 -> "Haut Risque (11–15 pts) : Risque d'IRA 26,1%" to "Risque de dialyse 1,09%"
        else -> "Très Haut Risque (≥ 16 pts) : Risque d'IRA 57,3%" to "Risque de dialyse 12,6%"
    }

    ToggleableClinicalListCard(
        badge = "NÉPHRO #2",
        title = "Score de Mehran — Risque de Néphropathie Induite par les Produits de Contraste",
        subtitle = "Stratification du risque d'IRA post-coronarographie / angioplastie et risque de dialyse",
        liveMetricBadge = "$mehranTotal pts",
        isMetricAlert = mehranTotal >= 11,
        accentColor = AccentBlue,
        expanded = isOpen("MEHRAN"),
        onToggle = { toggle("MEHRAN") }
    ) {
        ScoreToggleRow("Hypotension (PAS < 80 mmHg pendant ≥ 1h nécessitant drogues vasoactives)", "+5", mehranHypotension) { mehranHypotension = it }
        ScoreToggleRow("Ballon de Contre-Pulsion Intra-Aortique (CPIA) / Assistance mécanique", "+5", mehranIabp) { mehranIabp = it }
        ScoreToggleRow("Insuffisance Cardiaque Congestive (NYHA III/IV ou antécédent d'OAP)", "+5", mehranChf) { mehranChf = it }
        ScoreToggleRow("Âge > 75 ans", "+4", mehranAgeOver75) { mehranAgeOver75 = it }
        ScoreToggleRow("Anémie (Hte < 39% chez l'homme, < 36% chez la femme)", "+3", mehranAnemia) { mehranAnemia = it }
        ScoreToggleRow("Diabète", "+3", mehranDiabetes) { mehranDiabetes = it }
        OutlinedTextField(
            value = contrastVolumeMlText,
            onValueChange = { contrastVolumeMlText = it },
            label = { Text("Volume de Produit de Contraste (mL, +1 pt par 100 mL) • Pts Rénaux Auto : +$renalPts (DFG ${latestEgfr.toInt()})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        ScoreSummaryBanner(
            scoreTitle = "Score de Mehran : $mehranTotal pts ($mehranDialysisRisk)",
            primaryClassification = mehranRiskCat,
            clinicalGuidance = "Protocole de Prévention : Réduire au minimum le volume de contraste (viser Volume Contraste / DFG < 2,0–3,0), utiliser des produits de contraste iso/hypo-osmolaires, suspendre AINS et Metformine (si DFG < 30), et assurer une hydratation par NaCl 0,9% IV (1–1,5 mL/kg/h pendant 3–12h avant et 6–12h après la procédure en l'absence de surcharge pulmonaire).",
            isHighRisk = mehranTotal >= 11
        )
    }

    // --- 3. Fraction d'Excrétion du Sodium (FENa %) & de l'Urée (FEUrée %) ---
    var serumNaText by remember { mutableStateOf((sortedLabs.lastOrNull()?.sodiumMmolL ?: 138f).toString()) }
    var serumCrFenaText by remember { mutableStateOf(latestCr.toString()) }
    var urineNaText by remember { mutableStateOf("18") }
    var urineCrText by remember { mutableStateOf("120") }
    var serumBunText by remember { mutableStateOf((sortedLabs.lastOrNull()?.bunMgDl ?: 32f).toString()) }
    var urineUreaText by remember { mutableStateOf("450") }

    val sNa = (serumNaText.toFloatOrNull() ?: 138f).coerceAtLeast(1f)
    val sCr = (serumCrFenaText.toFloatOrNull() ?: 1.4f).coerceAtLeast(0.1f)
    val uNa = urineNaText.toFloatOrNull() ?: 18f
    val uCr = (urineCrText.toFloatOrNull() ?: 120f).coerceAtLeast(1f)
    val sBun = (serumBunText.toFloatOrNull() ?: 32f).coerceAtLeast(1f)
    val uUrea = urineUreaText.toFloatOrNull() ?: 450f

    val fena = ((uNa * sCr) / (sNa * uCr)) * 100f
    val feurea = ((uUrea * sCr) / (sBun * uCr)) * 100f

    ToggleableClinicalListCard(
        badge = "NÉPHRO #3",
        title = "FENa (%) & FEUrée (%) — IRA Fonctionnelle vs Organique (NTA)",
        subtitle = "Essentiel chez le patient sous Diurétiques de l'Anse IV (où FEUrée ≤ 35% confirme l'origine Fonctionnelle)",
        liveMetricBadge = "FENa ${"%.1f".format(fena)}% • FEUrée ${"%.0f".format(feurea)}%",
        isMetricAlert = fena > 2.0f && feurea > 50f,
        accentColor = EchoViolet,
        expanded = isOpen("FENA"),
        onToggle = { toggle("FENA") }
    ) {
        Text(
            "Indispensable chez les insuffisants cardiaques sous furosémide IV (où la FENa est faussement augmentée > 1% ; la FEUrée ≤ 35% reste très fiable pour affirmer l'hypoperfusion fonctionnelle) :",
            fontSize = 13.sp,
            color = CardioTheme.colors.subtleText
        )
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(serumNaText, { serumNaText = it }, label = { Text("Na+ Sérique (mmol/L)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(serumCrFenaText, { serumCrFenaText = it }, label = { Text("Créat Sérique (mg/dL)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(urineNaText, { urineNaText = it }, label = { Text("Na+ Urinaire (mmol/L)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(urineCrText, { urineCrText = it }, label = { Text("Créat Urinaire (mg/dL)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(serumBunText, { serumBunText = it }, label = { Text("Urée Sérique (mg/dL)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(urineUreaText, { urineUreaText = it }, label = { Text("Urée Urinaire (mg/dL)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        ScoreSummaryBanner(
            scoreTitle = "FENa : ${"%.2f".format(fena)}%   |   FEUrée : ${"%.1f".format(feurea)}%",
            primaryClassification = when {
                fena < 1.0f || feurea <= 35f -> "IRA PRÉ-RÉNALE / FONCTIONNELLE (FENa < 1% ou FEUrée ≤ 35% sous diurétiques)"
                fena > 2.0f && feurea > 50f -> "IRA ORGANIQUE / NÉCROSE TUBULAIRE AIGUË (NTA : FENa > 2% et FEUrée > 50%)"
                else -> "Forme Indéterminée / Mixte (FENa 1–2%, FEUrée 35–50%)"
            },
            clinicalGuidance = "Interprétation : Sans diurétiques récents, une FENa < 1% traduit une avidité rénale en sodium (hypovolémie vraie ou bas débit / congestion cardio-rénale). Sous diurétiques de l'anse, se fier à la FEUrée : ≤ 35% confirme l'origine pré-rénale/fonctionnelle ; > 50% oriente vers une NTA organique.",
            isHighRisk = fena > 2.0f && feurea > 50f
        )
    }

    // --- 4. Trou Anionique Plasmatique, TA Corrigé pour l'Albumine & Delta-Delta ---
    var agNaText by remember { mutableStateOf((sortedLabs.lastOrNull()?.sodiumMmolL ?: 138f).toString()) }
    var agClText by remember { mutableStateOf("101") }
    var agHco3Text by remember { mutableStateOf("18") }
    var agAlbuminText by remember { mutableStateOf((sortedLabs.lastOrNull()?.albuminGDl ?: 3.5f).toString()) }

    val agNa = agNaText.toFloatOrNull() ?: 138f
    val agCl = agClText.toFloatOrNull() ?: 101f
    val agHco3 = (agHco3Text.toFloatOrNull() ?: 18f).coerceAtLeast(2f)
    val agAlb = agAlbuminText.toFloatOrNull() ?: 4.0f
    val rawAg = agNa - (agCl + agHco3)
    val corrAg = rawAg + 2.5f * (4.0f - agAlb)
    val deltaAg = (corrAg - 12f).coerceAtLeast(0f)
    val deltaHco3 = (24f - agHco3).coerceAtLeast(0.5f)
    val deltaRatio = deltaAg / deltaHco3

    ToggleableClinicalListCard(
        badge = "NÉPHRO #4",
        title = "Trou Anionique Plasmatique, TA Corrigé & Delta-Delta (ΔTA/ΔHCO₃⁻)",
        subtitle = "Différencie Acidose Lactique / Cétoacidose / Urémie vs Alcalose de Contraction sous Diurétiques",
        liveMetricBadge = "TA Corr ${"%.1f".format(corrAg)} • Δ/Δ ${"%.1f".format(deltaRatio)}",
        isMetricAlert = corrAg > 14f,
        accentColor = AlertCrimson,
        expanded = isOpen("ANION_GAP"),
        onToggle = { toggle("ANION_GAP") }
    ) {
        FlowRow(maxItemsInEachRow = 4, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(agNaText, { agNaText = it }, label = { Text("Na+ (mmol/L)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(agClText, { agClText = it }, label = { Text("Cl- (mmol/L)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(agHco3Text, { agHco3Text = it }, label = { Text("HCO3- (mmol/L)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(agAlbuminText, { agAlbuminText = it }, label = { Text("Albumine (g/dL)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        ScoreSummaryBanner(
            scoreTitle = "TA Brut : ${"%.1f".format(rawAg)}  |  TA Corrigé Albumine : ${"%.1f".format(corrAg)} mEq/L  |  Δ/Δ : ${"%.2f".format(deltaRatio)}",
            primaryClassification = when {
                corrAg <= 12f -> "Trou Anionique Normal (≤ 12 mEq/L) — Acidose hyperchlorémique (pertes digestives, sérum salé) ou alcalose diurétique surajoutée"
                deltaRatio < 1.0f -> "Acidose Mixte : Haut Trou Anionique + Acidose Hyperchlorémique à TA normal (Δ/Δ < 1,0)"
                deltaRatio <= 2.0f -> "Acidose Métabolique Pure à Haut Trou Anionique (Δ/Δ 1,0–2,0 : Lactates, Cétoacidose / acidocétose euglycémique iSGLT2, Urémie)"
                else -> "Haut Trou Anionique + Alcalose Métabolique Concomitante (Δ/Δ > 2,0 : ex. Acidose Lactique de Choc + Alcalose de contraction sous Furosémide)"
            },
            clinicalGuidance = "Formule : TA Corrigé = [Na⁺ - (Cl⁻ + HCO₃⁻)] + 2,5 × (4,0 - Albumine). Chez les patients hospitalisés sous iSGLT2 avec glycémie normale mais TA corrigé > 14, doser systématiquement la cétonémie/cétonurie pour éliminer une acidocétose euglycémique.",
            isHighRisk = corrAg > 14f
        )
    }

    // --- 5. Natrémie Corrigée de l'Hyperglycémie & Déficit en Eau Libre ---
    var corrNaMeasuredText by remember { mutableStateOf((sortedLabs.lastOrNull()?.sodiumMmolL ?: 132f).toString()) }
    var corrGlucoseText by remember { mutableStateOf((sortedLabs.lastOrNull()?.fastingGlucoseMgDl ?: 280f).toString()) }
    var corrWeightText by remember { mutableStateOf((p?.weightKg ?: 75f).toString()) }

    val mNa = corrNaMeasuredText.toFloatOrNull() ?: 135f
    val mGluc = corrGlucoseText.toFloatOrNull() ?: 100f
    val mWt = corrWeightText.toFloatOrNull() ?: 75f
    val katzNa = mNa + 0.016f * (mGluc - 100f).coerceAtLeast(0f)
    val hillierNa = mNa + 0.024f * (mGluc - 100f).coerceAtLeast(0f)
    val tbwFactor = if (p?.sex?.name == "FEMALE") 0.5f else 0.6f
    val freeWaterDeficitL = if (katzNa > 140f) (tbwFactor * mWt * ((katzNa / 140f) - 1f)).coerceAtLeast(0f) else 0f

    ToggleableClinicalListCard(
        badge = "NÉPHRO #5",
        title = "Natrémie Corrigée de l'Hyperglycémie (Katz & Hillier) & Déficit en Eau Libre",
        subtitle = "Vraie Natrémie Sérique dans l'Acidocétose/Syndrome Hyperosmolaire & Correction de l'Hypernatrémie",
        liveMetricBadge = "Na⁺ Corr ${"%.1f".format(katzNa)} mmol/L",
        isMetricAlert = katzNa < 130f || katzNa > 145f,
        accentColor = NephroTeal,
        expanded = isOpen("CORRECTED_NA"),
        onToggle = { toggle("CORRECTED_NA") }
    ) {
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(corrNaMeasuredText, { corrNaMeasuredText = it }, label = { Text("Na+ Mesuré (mmol/L)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(corrGlucoseText, { corrGlucoseText = it }, label = { Text("Glycémie (mg/dL)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(corrWeightText, { corrWeightText = it }, label = { Text("Poids (kg)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        ScoreSummaryBanner(
            scoreTitle = "Na⁺ Corrigé Katz : ${"%.1f".format(katzNa)} mmol/L  |  Hillier : ${"%.1f".format(hillierNa)} mmol/L",
            primaryClassification = if (freeWaterDeficitL > 0f) "Hypernatrémie Réelle — Déficit Estimé en Eau Libre : ${"%.2f".format(freeWaterDeficitL)} Litres" else "Hyponatrémie Réelle / Normonatrémie (Na⁺ Corrigé ${"%.1f".format(katzNa)} mmol/L)",
            clinicalGuidance = "Règle de Sécurité Absolue : Ne jamais corriger une hyponatrémie ou hypernatrémie chronique plus rapidement que ≤ 8–10 mmol/L par 24 heures (≤ 6–8 mmol/L/24h si dénutrition sévère) afin d'éviter la Myélinolyse Centropontine ou l'œdème cérébral aigu.",
            isHighRisk = katzNa < 130f || katzNa > 145f
        )
    }
}

// =============================================================================================
// 4. SCORES DE PNEUMOLOGIE, EMBOLIE PULMONAIRE & MTEV (9)
//    (Wells EP, sPESI, PERC, Wells TVP, CURB-65, PaO2/FiO2 & ROX, STOP-BANG, Padoue MTEV, IMPROVE Hémorragie)
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PulmonaryAndVteScoresView(chart: PatientCompleteChart?) {
    val p = chart?.patient
    val latestLab = chart?.labResults?.maxByOrNull { it.collectedAtEpochMillis }

    val allPulmIds = listOf("WELLS_PE", "SPESI", "PERC", "WELLS_DVT", "CURB65", "PF_ROX", "STOPBANG", "PADUA_VTE", "IMPROVE_BLEED")
    val expandedIds = remember { mutableStateListOf<String>() }
    fun isOpen(id: String) = id in expandedIds
    fun toggle(id: String) {
        if (id in expandedIds) {
            expandedIds.remove(id)
        } else {
            expandedIds.clear()
            expandedIds.add(id)
        }
    }

    ScoreListHeaderBar(
        title = "Scores Pneumologie, Embolie Pulmonaire & MTEV (9)",
        subtitle = "Touchez n'importe quel score pour dérouler ou masquer son calculateur interactif",
        allExpanded = expandedIds.size == allPulmIds.size,
        onToggleAll = {
            if (expandedIds.size == allPulmIds.size) expandedIds.clear()
            else { expandedIds.clear(); expandedIds.addAll(allPulmIds) }
        }
    )

    // --- 1. Score de Wells pour Embolie Pulmonaire ---
    var peDvtSigns by remember { mutableStateOf(false) }
    var peMostLikely by remember { mutableStateOf(p?.primaryDiagnoses?.contains(PrimaryCardiologyDiagnosis.PULMONARY_EMBOLISM) == true) }
    var peHrOver100 by remember { mutableStateOf((p?.admissionHeartRateBpm ?: 80) > 100) }
    var peImmobilizationSurgery by remember { mutableStateOf(false) }
    var pePriorVte by remember { mutableStateOf(false) }
    var peHemoptysis by remember { mutableStateOf(false) }
    var peMalignancy by remember { mutableStateOf(false) }

    val wellsPeScore = (if (peDvtSigns) 3.0f else 0f) +
        (if (peMostLikely) 3.0f else 0f) +
        (if (peHrOver100) 1.5f else 0f) +
        (if (peImmobilizationSurgery) 1.5f else 0f) +
        (if (pePriorVte) 1.5f else 0f) +
        (if (peHemoptysis) 1.0f else 0f) +
        (if (peMalignancy) 1.0f else 0f)

    val patientAge = p?.age ?: 65
    val ageAdjustedDDimerCutoff = if (patientAge > 50) patientAge * 10 else 500
    val currentDDimer = latestLab?.dDimerNgMl

    val peThreeTier = when {
        wellsPeScore < 2.0f -> "Probabilité Faible (< 2 pts • ~1,3% d'incidence d'EP)"
        wellsPeScore <= 6.0f -> "Probabilité Intermédiaire (2–6 pts • ~16,2% d'incidence d'EP)"
        else -> "Probabilité Forte (> 6 pts • ~37,5–40,6% d'incidence d'EP)"
    }
    val peTwoTier = if (wellsPeScore <= 4.0f) {
        "EP Peu Probable (≤ 4,0 pts) → Doser D-Dimères us (Seuil ajusté pour l'âge à ${patientAge} ans : < $ageAdjustedDDimerCutoff ng/mL élimine l'EP)"
    } else {
        "EP Probable (> 4,0 pts) → Réaliser directement un Angioscanner Thoracique (et débuter anticoagulation si pas de CI)"
    }

    ToggleableClinicalListCard(
        badge = "PULM #1",
        title = "Score de Wells pour Embolie Pulmonaire (EP) + D-Dimères Ajustés à l'Âge",
        subtitle = "Probabilité clinique pré-test d'EP aiguë et seuil seuil D-Dimères us ajusté à l'âge (Âge × 10)",
        liveMetricBadge = "$wellsPeScore pts",
        isMetricAlert = wellsPeScore > 4.0f,
        accentColor = AccentBlue,
        expanded = isOpen("WELLS_PE"),
        onToggle = { toggle("WELLS_PE") }
    ) {
        ScoreToggleRow("Signes cliniques de TVP (œdème asymétrique de jambe, douleur à la palpation du mollet)", "+3,0", peDvtSigns) { peDvtSigns = it }
        ScoreToggleRow("Diagnostic d'EP le plus probable OU au moins aussi probable qu'un autre diagnostic", "+3,0", peMostLikely) { peMostLikely = it }
        ScoreToggleRow("Fréquence cardiaque > 100 bpm", "+1,5", peHrOver100) { peHrOver100 = it }
        ScoreToggleRow("Immobilisation ≥ 3 jours consécutifs OU chirurgie majeure dans les 4 semaines précédentes", "+1,5", peImmobilizationSurgery) { peImmobilizationSurgery = it }
        ScoreToggleRow("Antécédent documenté d'EP ou de TVP", "+1,5", pePriorVte) { pePriorVte = it }
        ScoreToggleRow("Hémoptysie", "+1,0", peHemoptysis) { peHemoptysis = it }
        ScoreToggleRow("Cancer actif (en cours de traitement, dans les 6 derniers mois ou palliatif)", "+1,0", peMalignancy) { peMalignancy = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score de Wells EP : $wellsPeScore pts",
            primaryClassification = peThreeTier,
            clinicalGuidance = peTwoTier + (currentDDimer?.let { "\n• D-Dimères actuels du patient : ${it.toInt()} ng/mL (Seuil ajusté à l'âge : $ageAdjustedDDimerCutoff ng/mL)" } ?: ""),
            isHighRisk = wellsPeScore > 4.0f
        )
    }

    // --- 2. Score PESI Simplifié (sPESI) pour Embolie Pulmonaire ---
    var spesiAgeOver80 by remember { mutableStateOf((p?.age ?: 65) > 80) }
    var spesiCancer by remember { mutableStateOf(false) }
    var spesiCardiopulm by remember { mutableStateOf(p?.comorbidities?.contains(Comorbidity.HEART_FAILURE) == true) }
    var spesiHr110 by remember { mutableStateOf((p?.admissionHeartRateBpm ?: 80) >= 110) }
    var spesiSbpUnder100 by remember { mutableStateOf((p?.admissionSystolicBpMmHg ?: 120) < 100) }
    var spesiSpo2Under90 by remember { mutableStateOf(false) }

    val spesiScore = listOf(spesiAgeOver80, spesiCancer, spesiCardiopulm, spesiHr110, spesiSbpUnder100, spesiSpo2Under90).count { it }

    ToggleableClinicalListCard(
        badge = "PULM #2",
        title = "Score PESI Simplifié (sPESI) — Sévérité et Mortalité à 30 Jours de l'EP",
        subtitle = "Stratification ESC : 0 pt (Faible Risque ~1,0%) vs ≥ 1 pt (Risque Élevé ~10,9%)",
        liveMetricBadge = "sPESI $spesiScore",
        isMetricAlert = spesiScore >= 1,
        accentColor = AccentBlue,
        expanded = isOpen("SPESI"),
        onToggle = { toggle("SPESI") }
    ) {
        ScoreToggleRow("Âge > 80 ans", "+1", spesiAgeOver80) { spesiAgeOver80 = it }
        ScoreToggleRow("Antécédent de Cancer", "+1", spesiCancer) { spesiCancer = it }
        ScoreToggleRow("Antécédent de Maladie Cardiopulmonaire Chronique (Insuffisance Cardiaque / BPCO)", "+1", spesiCardiopulm) { spesiCardiopulm = it }
        ScoreToggleRow("Fréquence Cardiaque ≥ 110 bpm", "+1", spesiHr110) { spesiHr110 = it }
        ScoreToggleRow("Pression Artérielle Systolique < 100 mmHg", "+1", spesiSbpUnder100) { spesiSbpUnder100 = it }
        ScoreToggleRow("Saturation Artérielle en Oxygène (SpO₂) < 90%", "+1", spesiSpo2Under90) { spesiSpo2Under90 = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score sPESI : $spesiScore pt(s)",
            primaryClassification = if (spesiScore == 0) "Faible Risque de Mortalité à 30 jours (~1,0%)" else "Risque Élevé de Mortalité à 30 jours (~10,9%)",
            clinicalGuidance = if (spesiScore == 0) "EP ESC à Faible Risque : Si le ventricule droit est normal à l'écho/angioscanner et la troponine est normale, envisager une prise en charge ambulatoire précoce sous AOD." else "EP ESC à Risque Intermédiaire / Élevé : Nécessite une surveillance hospitalière continue, une évaluation échocardiographique du VD et un dosage de la Troponine us.",
            isHighRisk = spesiScore >= 1
        )
    }

    // --- 3. Règle PERC (Exclusion de l'Embolie Pulmonaire) ---
    var percAge50 by remember { mutableStateOf((p?.age ?: 65) >= 50) }
    var percHr100 by remember { mutableStateOf((p?.admissionHeartRateBpm ?: 80) >= 100) }
    var percSpo2Under95 by remember { mutableStateOf(false) }
    var percLegSwelling by remember { mutableStateOf(false) }
    var percHemoptysis by remember { mutableStateOf(false) }
    var percSurgeryTrauma by remember { mutableStateOf(false) }
    var percPriorVte by remember { mutableStateOf(false) }
    var percHormoneUse by remember { mutableStateOf(false) }

    val percCount = listOf(percAge50, percHr100, percSpo2Under95, percLegSwelling, percHemoptysis, percSurgeryTrauma, percPriorVte, percHormoneUse).count { it }

    ToggleableClinicalListCard(
        badge = "PULM #3",
        title = "Règle PERC (Critères d'Exclusion de l'Embolie Pulmonaire)",
        subtitle = "8 critères d'exclusion au lit du malade chez les patients à faible probabilité pré-test (évite les D-Dimères)",
        liveMetricBadge = "$percCount / 8 Positifs",
        isMetricAlert = percCount > 0,
        accentColor = NephroTeal,
        expanded = isOpen("PERC"),
        onToggle = { toggle("PERC") }
    ) {
        ScoreToggleRow("Âge ≥ 50 ans", "Oui", percAge50) { percAge50 = it }
        ScoreToggleRow("Fréquence cardiaque ≥ 100 bpm", "Oui", percHr100) { percHr100 = it }
        ScoreToggleRow("SpO₂ < 95% en air ambiant", "Oui", percSpo2Under95) { percSpo2Under95 = it }
        ScoreToggleRow("Œdème unilatéral du membre inférieur", "Oui", percLegSwelling) { percLegSwelling = it }
        ScoreToggleRow("Hémoptysie", "Oui", percHemoptysis) { percHemoptysis = it }
        ScoreToggleRow("Chirurgie ou traumatisme récent (≤ 4 semaines nécessitant anesthésie générale)", "Oui", percSurgeryTrauma) { percSurgeryTrauma = it }
        ScoreToggleRow("Antécédent d'EP ou de TVP", "Oui", percPriorVte) { percPriorVte = it }
        ScoreToggleRow("Traitement hormonal œstrogénique en cours", "Oui", percHormoneUse) { percHormoneUse = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Critères PERC Positifs : $percCount / 8",
            primaryClassification = if (percCount == 0) "PERC NÉGATIF (0/8) — Embolie Pulmonaire Écartée" else "PERC POSITIF ($percCount/8) — Ne permet pas d'exclure l'EP par la règle PERC",
            clinicalGuidance = if (percCount == 0) "Tous les 8 critères PERC sont absents (risque < 1,5% si faible probabilité pré-test) ; aucun dosage de D-dimères n'est nécessaire." else "Calculer le score de Wells et doser les D-Dimères us ou demander un angioscanner.",
            isHighRisk = percCount > 0
        )
    }

    // --- 4. Score de Wells pour Thrombose Veineuse Profonde (TVP) ---
    var dvtCancer by remember { mutableStateOf(false) }
    var dvtParalysisCast by remember { mutableStateOf(false) }
    var dvtBedriddenSurgery by remember { mutableStateOf(false) }
    var dvtTenderness by remember { mutableStateOf(false) }
    var dvtEntireLegSwollen by remember { mutableStateOf(false) }
    var dvtCalfSwelling3cm by remember { mutableStateOf(false) }
    var dvtPittingEdema by remember { mutableStateOf(false) }
    var dvtCollateralVeins by remember { mutableStateOf(false) }
    var dvtPriorDvt by remember { mutableStateOf(false) }
    var dvtAltDiagnosisLikely by remember { mutableStateOf(false) }

    val wellsDvtScore = (if (dvtCancer) 1 else 0) + (if (dvtParalysisCast) 1 else 0) + (if (dvtBedriddenSurgery) 1 else 0) +
        (if (dvtTenderness) 1 else 0) + (if (dvtEntireLegSwollen) 1 else 0) + (if (dvtCalfSwelling3cm) 1 else 0) +
        (if (dvtPittingEdema) 1 else 0) + (if (dvtCollateralVeins) 1 else 0) + (if (dvtPriorDvt) 1 else 0) -
        (if (dvtAltDiagnosisLikely) 2 else 0)

    ToggleableClinicalListCard(
        badge = "PULM #4",
        title = "Score de Wells pour Thrombose Veineuse Profonde (TVP)",
        subtitle = "Probabilité pré-test de TVP des membres inférieurs (D-Dimères vs Écho-Doppler de compression)",
        liveMetricBadge = "$wellsDvtScore pts",
        isMetricAlert = wellsDvtScore >= 2,
        accentColor = EchoViolet,
        expanded = isOpen("WELLS_DVT"),
        onToggle = { toggle("WELLS_DVT") }
    ) {
        ScoreToggleRow("Cancer actif (traitement en cours, dans les 6 derniers mois ou soins palliatifs)", "+1", dvtCancer) { dvtCancer = it }
        ScoreToggleRow("Paralysie, parésie ou plâtre récent d'un membre inférieur", "+1", dvtParalysisCast) { dvtParalysisCast = it }
        ScoreToggleRow("Alitement récent ≥ 3 jours OU chirurgie majeure dans les 12 dernières semaines", "+1", dvtBedriddenSurgery) { dvtBedriddenSurgery = it }
        ScoreToggleRow("Douleur localisée sur le trajet du système veineux profond", "+1", dvtTenderness) { dvtTenderness = it }
        ScoreToggleRow("Œdème de l'ensemble du membre inférieur", "+1", dvtEntireLegSwollen) { dvtEntireLegSwollen = it }
        ScoreToggleRow("Circonférence du mollet > 3 cm par rapport au mollet controlatéral asymptomatique", "+1", dvtCalfSwelling3cm) { dvtCalfSwelling3cm = it }
        ScoreToggleRow("Œdème prenant le godet prédominant sur le membre symptomatique", "+1", dvtPittingEdema) { dvtPittingEdema = it }
        ScoreToggleRow("Veines superficielles collatérales visibles (non variqueuses)", "+1", dvtCollateralVeins) { dvtCollateralVeins = it }
        ScoreToggleRow("Antécédent documenté de TVP", "+1", dvtPriorDvt) { dvtPriorDvt = it }
        ScoreToggleRow("Diagnostic alternatif au moins aussi probable que la TVP", "-2", dvtAltDiagnosisLikely) { dvtAltDiagnosisLikely = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score de Wells TVP : $wellsDvtScore pt(s)",
            primaryClassification = when {
                wellsDvtScore <= 0 -> "Faible Probabilité (≤ 0 pt • Risque TVP ~5%)"
                wellsDvtScore in 1..2 -> "Probabilité Modérée (1–2 pts • Risque TVP ~17%)"
                else -> "Forte Probabilité (≥ 3 pts • Risque TVP ~53%)"
            },
            clinicalGuidance = if (wellsDvtScore <= 1) "TVP Peu Probable (≤ 1 pt) → Doser D-Dimères us en première intention." else "TVP Probable (≥ 2 pts) → Réaliser directement un Écho-Doppler veineux de compression.",
            isHighRisk = wellsDvtScore >= 2
        )
    }

    // --- 5. Score de Gravité CURB-65 pour Pneumonie ---
    var curbConfusion by remember { mutableStateOf(false) }
    var curbUrea by remember { mutableStateOf((latestLab?.bunMgDl ?: 18f) > 19f) }
    var curbRr30 by remember { mutableStateOf(false) }
    var curbBp by remember { mutableStateOf((p?.admissionSystolicBpMmHg ?: 120) < 90 || (p?.admissionDiastolicBpMmHg ?: 75) <= 60) }
    var curbAge65 by remember { mutableStateOf((p?.age ?: 65) >= 65) }
    val curbScore = listOf(curbConfusion, curbUrea, curbRr30, curbBp, curbAge65).count { it }

    ToggleableClinicalListCard(
        badge = "PULM #5",
        title = "Score de Gravité CURB-65 des Pneumonies Aiguës Communautaires",
        subtitle = "Confusion, Urémie (Urée > 7 mmol/L), FR ≥ 30, PA < 90/60 & Âge ≥ 65 (0–5 pts)",
        liveMetricBadge = "$curbScore / 5 pts",
        isMetricAlert = curbScore >= 2,
        accentColor = AmberWarn,
        expanded = isOpen("CURB65"),
        onToggle = { toggle("CURB65") }
    ) {
        ScoreToggleRow("C — Confusion (désorientation d'apparition récente)", "+1", curbConfusion) { curbConfusion = it }
        ScoreToggleRow("U — Urémie (Urée sérique > 7 mmol/L ou BUN > 19 mg/dL)", "+1", curbUrea) { curbUrea = it }
        ScoreToggleRow("R — Fréquence Respiratoire (Respiratory Rate) ≥ 30 cycles/min", "+1", curbRr30) { curbRr30 = it }
        ScoreToggleRow("B — Pression Artérielle : PAS < 90 mmHg OU PAD ≤ 60 mmHg", "+1", curbBp) { curbBp = it }
        ScoreToggleRow("65 — Âge ≥ 65 ans", "+1", curbAge65) { curbAge65 = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score CURB-65 : $curbScore / 5 pts",
            primaryClassification = when (curbScore) {
                0, 1 -> "Faible Gravité (0–1 pt • Mortalité < 3%) — Prise en charge ambulatoire possible si stable"
                2 -> "Gravité Modérée (2 pts • Mortalité ~9%) — Hospitalisation en médecine requise"
                else -> "Pneumonie Sévère (3–5 pts • Mortalité 15–40%) — Évaluation urgente pour réanimation / soins intensifs"
            },
            clinicalGuidance = "Chez les patients hospitalisés en cardiologie présentant une décompensation congestive et un infiltrat pulmonaire, différencier la congestion de la pneumonie grâce à la Procalcitonine (> 0,25–0,5 ng/mL en faveur d'une infection bactérienne), l'échographie pleuro-pulmonaire (lignes B vs consolidation hépatisée) et le NT-proBNP.",
            isHighRisk = curbScore >= 2
        )
    }

    // --- 6. Rapport PaO2/FiO2 (Horowitz / Berlin) & Indice ROX ---
    var pao2Input by remember { mutableStateOf((latestLab?.pao2MmHg ?: 82f).toString()) }
    var spo2Input by remember { mutableStateOf((latestLab?.sao2Percent ?: 95f).toString()) }
    var fio2PercentInput by remember { mutableStateOf("40") }
    var rrInput by remember { mutableStateOf("22") }

    val pao2Val = pao2Input.toFloatOrNull() ?: 80f
    val spo2Val = spo2Input.toFloatOrNull() ?: 95f
    val fio2Frac = ((fio2PercentInput.toFloatOrNull() ?: 21f) / 100f).coerceIn(0.21f, 1.0f)
    val rrVal = (rrInput.toFloatOrNull() ?: 20f).coerceAtLeast(5f)

    val pfRatio = (pao2Val / fio2Frac).roundToInt()
    val roxIndex = (spo2Val / fio2Frac) / rrVal

    ToggleableClinicalListCard(
        badge = "PULM #6",
        title = "Rapport PaO₂ / FiO₂ (Horowitz / Berlin SDRA) & Indice ROX",
        subtitle = "Gradation de l'insuffisance respiratoire hypoxémique et prédiction d'échec de l'Oxygénothérapie Haut Débit (OHD)",
        liveMetricBadge = "P/F $pfRatio • ROX ${"%.1f".format(roxIndex)}",
        isMetricAlert = pfRatio <= 200 || roxIndex < 3.85f,
        accentColor = AccentBlue,
        expanded = isOpen("PF_ROX"),
        onToggle = { toggle("PF_ROX") }
    ) {
        FlowRow(maxItemsInEachRow = 4, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(pao2Input, { pao2Input = it }, label = { Text("PaO₂ (mmHg)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(spo2Input, { spo2Input = it }, label = { Text("SpO₂ (%)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(fio2PercentInput, { fio2PercentInput = it }, label = { Text("FiO₂ (%)", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(rrInput, { rrInput = it }, label = { Text("Fréq Resp", fontSize = 11.sp) }, singleLine = true, modifier = Modifier.weight(1f))
        }
        ScoreSummaryBanner(
            scoreTitle = "PaO₂ / FiO₂ : $pfRatio mmHg   |   Indice ROX : ${"%.2f".format(roxIndex)}",
            primaryClassification = when {
                pfRatio <= 100 -> "Hypoxémie Sévère / SDRA Sévère (P/F ≤ 100 mmHg)"
                pfRatio <= 200 -> "Hypoxémie Modérée / SDRA Modéré (P/F 101–200 mmHg)"
                pfRatio <= 300 -> "Hypoxémie Légère / SDRA Léger ou OAP Congestif (P/F 201–300 mmHg)"
                else -> "Rapport d'Oxygénation Normal (P/F > 300 mmHg)"
            },
            clinicalGuidance = "Indice ROX = (SpO₂ / FiO₂) / FR : ≥ 4,88 prédit le succès de l'Oxygénothérapie Haut Débit (Optiflow/OHD) ; < 3,85 indique un risque majeur d'échec de l'OHD et la nécessité d'une intubation orotrachéale sans retard.",
            isHighRisk = pfRatio <= 200 || roxIndex < 3.85f
        )
    }

    // --- 7. Score STOP-BANG pour Syndrome d'Apnées Obstructives du Sommeil (SAOS) ---
    var sbSnoring by remember { mutableStateOf(true) }
    var sbTired by remember { mutableStateOf(false) }
    var sbObservedApnea by remember { mutableStateOf(false) }
    var sbPressureHtn by remember { mutableStateOf(p?.comorbidities?.contains(Comorbidity.HYPERTENSION) == true) }
    var sbBmiOver35 by remember { mutableStateOf(false) }
    var sbAgeOver50 by remember { mutableStateOf((p?.age ?: 65) > 50) }
    var sbNeckOver40 by remember { mutableStateOf(false) }
    var sbMale by remember { mutableStateOf(p?.sex?.name == "MALE") }
    val stopBangScore = listOf(sbSnoring, sbTired, sbObservedApnea, sbPressureHtn, sbBmiOver35, sbAgeOver50, sbNeckOver40, sbMale).count { it }

    ToggleableClinicalListCard(
        badge = "PULM #7",
        title = "Score STOP-BANG — Dépistage du SAOS (Facteur de FA & HTA Résistante)",
        subtitle = "Dépistage en 8 items du SAOS Modéré à Sévère chez les patients coronariens, hypertendus ou en FA",
        liveMetricBadge = "$stopBangScore / 8 pts",
        isMetricAlert = stopBangScore >= 5,
        accentColor = DeepNavy,
        expanded = isOpen("STOPBANG"),
        onToggle = { toggle("STOPBANG") }
    ) {
        ScoreToggleRow("S — Snoring (Ronflement bruyant)", "+1", sbSnoring) { sbSnoring = it }
        ScoreToggleRow("T — Tired (Fatigue ou somnolence diurne excessive)", "+1", sbTired) { sbTired = it }
        ScoreToggleRow("O — Observed (Pauses respiratoires ou étouffements observés par l'entourage)", "+1", sbObservedApnea) { sbObservedApnea = it }
        ScoreToggleRow("P — Pressure (Hypertension artérielle traitée ou non)", "+1", sbPressureHtn) { sbPressureHtn = it }
        ScoreToggleRow("B — BMI (IMC > 35 kg/m²)", "+1", sbBmiOver35) { sbBmiOver35 = it }
        ScoreToggleRow("A — Age (Âge > 50 ans)", "+1", sbAgeOver50) { sbAgeOver50 = it }
        ScoreToggleRow("N — Neck (Tour de cou > 40 cm)", "+1", sbNeckOver40) { sbNeckOver40 = it }
        ScoreToggleRow("G — Gender (Sexe masculin)", "+1", sbMale) { sbMale = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score STOP-BANG : $stopBangScore / 8 pts",
            primaryClassification = when (stopBangScore) {
                in 0..2 -> "Faible Risque de SAOS Modéré à Sévère (0–2 pts)"
                in 3..4 -> "Risque Intermédiaire de SAOS (3–4 pts)"
                else -> "Haut Risque de SAOS Modéré à Sévère (5–8 pts) — Adresser pour Polygraphie / Polysomnographie & PPC"
            },
            clinicalGuidance = "Un SAOS non traité double le risque de récidive de Fibrillation Atriale après cardioversion ou ablation, et constitue la 1re cause secondaire d'HTA résistante et de bradyarythmies nocturnes.",
            isHighRisk = stopBangScore >= 5
        )
    }

    // --- 8. Score Prédictif de Padoue pour Thromboprophylaxie MTEV ---
    var padCancer by remember { mutableStateOf(false) }
    var padPriorVte by remember { mutableStateOf(false) }
    var padReducedMobility by remember { mutableStateOf(true) }
    var padThrombophilia by remember { mutableStateOf(false) }
    var padRecentTraumaSurg by remember { mutableStateOf(false) }
    var padAge70 by remember { mutableStateOf((p?.age ?: 65) >= 70) }
    var padHeartRespFailure by remember { mutableStateOf(p?.comorbidities?.contains(Comorbidity.HEART_FAILURE) == true) }
    var padAmiStroke by remember { mutableStateOf(p?.primaryDiagnoses?.contains(PrimaryCardiologyDiagnosis.STEMI) == true || p?.primaryDiagnoses?.contains(PrimaryCardiologyDiagnosis.NSTEMI) == true) }
    var padInfectionRheum by remember { mutableStateOf(false) }
    var padObesityBmi30 by remember { mutableStateOf(false) }
    var padHormoneTx by remember { mutableStateOf(false) }

    val paduaScore = (if (padCancer) 3 else 0) +
        (if (padPriorVte) 3 else 0) +
        (if (padReducedMobility) 3 else 0) +
        (if (padThrombophilia) 3 else 0) +
        (if (padRecentTraumaSurg) 2 else 0) +
        (if (padAge70) 1 else 0) +
        (if (padHeartRespFailure) 1 else 0) +
        (if (padAmiStroke) 1 else 0) +
        (if (padInfectionRheum) 1 else 0) +
        (if (padObesityBmi30) 1 else 0) +
        (if (padHormoneTx) 1 else 0)

    ToggleableClinicalListCard(
        badge = "PULM #8",
        title = "Score Prédictif de Padoue — Thromboprophylaxie MTEV chez le Patient Hospitalisé",
        subtitle = "Identifie les patients de cardiologie/médecine nécessitant une prophylaxie par HBPM / HNF (≥ 4 pts)",
        liveMetricBadge = "Padoue $paduaScore pts",
        isMetricAlert = paduaScore >= 4,
        accentColor = AccentBlue,
        expanded = isOpen("PADUA_VTE"),
        onToggle = { toggle("PADUA_VTE") }
    ) {
        ScoreToggleRow("Cancer actif (métastases ou chimio/radiothérapie dans les 6 derniers mois)", "+3", padCancer) { padCancer = it }
        ScoreToggleRow("Antécédent de MTEV (hors thrombose veineuse superficielle)", "+3", padPriorVte) { padPriorVte = it }
        ScoreToggleRow("Mobilité réduite (alitement avec lever fauteuil seul ≥ 3 jours)", "+3", padReducedMobility) { padReducedMobility = it }
        ScoreToggleRow("Thrombophilie biologique connue", "+3", padThrombophilia) { padThrombophilia = it }
        ScoreToggleRow("Traumatisme récent et/ou chirurgie dans le mois précédent (≤ 1 mois)", "+2", padRecentTraumaSurg) { padRecentTraumaSurg = it }
        ScoreToggleRow("Âge avancé (≥ 70 ans)", "+1", padAge70) { padAge70 = it }
        ScoreToggleRow("Insuffisance cardiaque et/ou insuffisance respiratoire", "+1", padHeartRespFailure) { padHeartRespFailure = it }
        ScoreToggleRow("Infarctus aigu du myocarde ou AVC ischémique", "+1", padAmiStroke) { padAmiStroke = it }
        ScoreToggleRow("Infection aiguë et/ou poussée rhumatologique", "+1", padInfectionRheum) { padInfectionRheum = it }
        ScoreToggleRow("Obésité (IMC ≥ 30 kg/m²)", "+1", padObesityBmi30) { padObesityBmi30 = it }
        ScoreToggleRow("Traitement hormonal œstrogénique en cours", "+1", padHormoneTx) { padHormoneTx = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score de Padoue : $paduaScore pts",
            primaryClassification = if (paduaScore >= 4) "HAUT RISQUE THROMBOEMBOLIQUE (≥ 4 pts • Risque MTEV 11,0% sans prophylaxie)" else "Faible Risque Thromboembolique (< 4 pts • Risque MTEV 0,3%)",
            clinicalGuidance = if (paduaScore >= 4) "Indication formelle d'une thromboprophylaxie pharmacologique hospitalière : Énoxaparine 40 mg SC 1×/j (ou 20 mg SC 1×/j si DFG 15–29 mL/min ; HNF 5000 UI SC 2 à 3×/j si DFG < 15 mL/min), sauf si le score de saignement IMPROVE est ≥ 7." else "Mobilisation précoce et hydratation ; prophylaxie pharmacologique non indiquée systématiquement.",
            isHighRisk = paduaScore >= 4
        )
    }

    // --- 9. Score de Risque Hémorragique IMPROVE ---
    var impUlcer by remember { mutableStateOf(false) }
    var impBleed3m by remember { mutableStateOf(false) }
    var impPlateletsUnder50 by remember { mutableStateOf((latestLab?.plateletsKUl ?: 210f) < 50f) }
    var impAgeCat by remember {
        val age = p?.age ?: 65
        mutableIntStateOf(if (age >= 85) 2 else if (age >= 40) 1 else 0)
    }
    var impHepaticFailure by remember { mutableStateOf((latestLab?.inr ?: 1.1f) > 1.5f) }
    var impRenalCat by remember {
        val egfr = latestLab?.calculatedEgfrMlMin ?: 65f
        mutableIntStateOf(if (egfr < 30f) 2 else if (egfr < 60f) 1 else 0)
    }
    var impIcuCcuStay by remember { mutableStateOf(true) }
    var impCvc by remember { mutableStateOf(false) }
    var impRheum by remember { mutableStateOf(false) }
    var impCancer by remember { mutableStateOf(false) }
    var impMale by remember { mutableStateOf(p?.sex?.name == "MALE") }

    val improveScore = (if (impUlcer) 4.5f else 0f) +
        (if (impBleed3m) 4.0f else 0f) +
        (if (impPlateletsUnder50) 4.0f else 0f) +
        (when (impAgeCat) { 2 -> 3.5f; 1 -> 1.5f; else -> 0f }) +
        (if (impHepaticFailure) 2.5f else 0f) +
        (when (impRenalCat) { 2 -> 2.5f; 1 -> 1.0f; else -> 0f }) +
        (if (impIcuCcuStay) 2.5f else 0f) +
        (if (impCvc) 2.0f else 0f) +
        (if (impRheum) 2.0f else 0f) +
        (if (impCancer) 2.0f else 0f) +
        (if (impMale) 1.0f else 0f)

    ToggleableClinicalListCard(
        badge = "PULM #9",
        title = "Score de Risque Hémorragique IMPROVE — Patients Médicaux Hospitalisés",
        subtitle = "Pèse le bénéfice de la thromboprophylaxie vs le risque d'hémorragie majeure (≥ 7,0 pts = Risque Élevé)",
        liveMetricBadge = "IMPROVE $improveScore",
        isMetricAlert = improveScore >= 7.0f,
        accentColor = AlertCrimson,
        expanded = isOpen("IMPROVE_BLEED"),
        onToggle = { toggle("IMPROVE_BLEED") }
    ) {
        ScoreToggleRow("Ulcère gastroduodénal actif", "+4,5", impUlcer) { impUlcer = it }
        ScoreToggleRow("Saignement au cours des 3 mois précédant l'admission", "+4,0", impBleed3m) { impBleed3m = it }
        ScoreToggleRow("Plaquettes < 50 × 10⁹/L (< 50 000 /µL)", "+4,0", impPlateletsUnder50) { impPlateletsUnder50 = it }
        MultiChoiceCriterionRow("Catégorie d'Âge", listOf("< 40 ans (0)", "40–84 ans (+1,5)", "≥ 85 ans (+3,5)"), impAgeCat) { impAgeCat = it }
        MultiChoiceCriterionRow("Fonction Rénale (DFG)", listOf("≥ 60 mL/min (0)", "30–59 mL/min (+1,0)", "< 30 mL/min (+2,5)"), impRenalCat) { impRenalCat = it }
        ScoreToggleRow("Insuffisance hépatique (INR > 1,5)", "+2,5", impHepaticFailure) { impHepaticFailure = it }
        ScoreToggleRow("Admission en Soins Intensifs / Surveillance Continue", "+2,5", impIcuCcuStay) { impIcuCcuStay = it }
        ScoreToggleRow("Cathéter veineux central (CVC)", "+2,0", impCvc) { impCvc = it }
        ScoreToggleRow("Pathologie rhumatologique systémique", "+2,0", impRheum) { impRheum = it }
        ScoreToggleRow("Cancer actif", "+2,0", impCancer) { impCancer = it }
        ScoreToggleRow("Sexe masculin", "+1,0", impMale) { impMale = it }
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        ScoreSummaryBanner(
            scoreTitle = "Score IMPROVE : $improveScore pts",
            primaryClassification = if (improveScore >= 7.0f) "HAUT RISQUE HÉMORRAGIQUE (≥ 7,0 pts • ~4,1% saignement majeur / 7,9% tout saignement)" else "Faible Risque Hémorragique (< 7,0 pts • ~0,4% saignement majeur)",
            clinicalGuidance = if (improveScore >= 7.0f) "Risque hémorragique élevé (≥ 7 pts) : Privilégier une thromboprophylaxie mécanique (bottes de compression pneumatique intermittente) plutôt qu'une anticoagulation pharmacologique jusqu'à résolution du risque hémorragique." else "L'administration d'une thromboprophylaxie pharmacologique (HBPM / HNF) est sûre si le score de Padoue est ≥ 4.",
            isHighRisk = improveScore >= 7.0f
        )
    }
}

@Composable
internal fun ScoreListHeaderBar(
    title: String,
    subtitle: String,
    allExpanded: Boolean,
    onToggleAll: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CardioTheme.colors.headerGradientStart,
        border = BorderStroke(1.dp, CardioTheme.colors.cardBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
        )
    }
}

// =============================================================================================
// Composants Stylisés Partagés
// =============================================================================================

@Composable
internal fun ScoreNumericField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun TimerMetricBox(
    title: String,
    value: String,
    subtitle: String,
    isAlert: Boolean,
    modifier: Modifier = Modifier
) {
    val cardioColors = CardioTheme.colors
    Surface(
        modifier = modifier.height(94.dp),
        color = if (isAlert) cardioColors.criticalContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.5.dp, if (isAlert) cardioColors.critical else cardioColors.cardBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isAlert) cardioColors.critical else cardioColors.subtleText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = value,
                fontSize = 20.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = if (isAlert) cardioColors.critical else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isAlert) cardioColors.critical else cardioColors.subtleText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AlgorithmStepRow(
    stepNumber: String,
    title: String,
    detail: String,
    badge: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, CardioTheme.colors.cardBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (badge.isNotBlank()) "$title ($badge)" else title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = detail,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun ScoreToggleRow(
    criterion: String,
    pointsLabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        color = if (checked) CardioTheme.colors.infoContainer.copy(alpha = 0.5f) else Color.Transparent,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = onCheckedChange)
            Text(
                text = if (pointsLabel.isNotBlank()) "$criterion  [$pointsLabel]" else criterion,
                fontSize = 13.5.sp,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MultiChoiceCriterionRow(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { idx, opt ->
                FilterChip(
                    selected = selectedIndex == idx,
                    onClick = { onSelect(idx) },
                    label = { Text(opt, fontSize = 12.sp) }
                )
            }
        }
    }
}

@Composable
internal fun ScoreSummaryBanner(
    scoreTitle: String,
    primaryClassification: String,
    clinicalGuidance: String,
    isHighRisk: Boolean
) {
    val cardioColors = CardioTheme.colors
    Surface(
        color = if (isHighRisk) cardioColors.criticalContainer else cardioColors.stableContainer,
        border = BorderStroke(1.2.dp, if (isHighRisk) cardioColors.critical.copy(alpha = 0.5f) else cardioColors.stable.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isHighRisk) Icons.Default.Warning else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isHighRisk) cardioColors.critical else cardioColors.stable,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = scoreTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isHighRisk) cardioColors.critical else cardioColors.stable
                )
            }
            Text(
                text = primaryClassification,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = clinicalGuidance,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
