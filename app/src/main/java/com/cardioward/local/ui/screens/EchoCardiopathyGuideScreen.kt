package com.cardioward.local.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.ui.theme.CardioTheme
import kotlin.math.PI

enum class EchoCardiopathyTab(val title: String) {
    ALL("Tous les Algorithmes & Scores Écho (16)"),
    NATIVE_VALVES("Valvulopathies Natives"),
    PROSTHETIC_VALVES("Prothèses & Fuites (PVL)"),
    RCM_VS_CP("CMR vs Péricardite Constrictive"),
    CARDIOMYOPATHIES("Cardiomyopathies & Scores"),
    PULMONARY_HTN_RV("Cœur Droit & HTAP (ESC/ERS)"),
    AORTA_SYNDROMES("Aorte & Dissection"),
    MASSES_SHUNTS("Masses, EI & Shunts (Qp/Qs)"),
    ACUTE_EMERGENCIES("Urgences Cardio & Swan-Ganz")
}

data class EchoDecisionStep(
    val stepNumber: String,
    val title: String,
    val detail: String,
    val thresholdBadge: String,
    val isAlert: Boolean = false
)

private val EchoNavy: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
private val EchoPrimaryContainer: Color
    @Composable get() = CardioTheme.colors.headerGradientStart
private val EchoBlue: Color
    @Composable get() = CardioTheme.colors.info
private val EchoRed: Color
    @Composable get() = CardioTheme.colors.critical
private val EchoGreen: Color
    @Composable get() = CardioTheme.colors.stable
private val EchoPurple: Color
    @Composable get() = MaterialTheme.colorScheme.primary
private val EchoTeal: Color
    @Composable get() = MaterialTheme.colorScheme.secondary
private val EchoAmber: Color
    @Composable get() = CardioTheme.colors.warning

/**
 * Carte de lancement dédiée (sans accordéon/toggle en ligne) partagée entre tous les scores cliniques,
 * guides ECG, guides échocardiographiques et scores de cardiomyopathies.
 * Cliquer sur n'importe quel outil l'ouvre dans sa propre fenêtre dédiée plein écran
 * avec calculateur interactif, physiopathologie, seuils, conduite à tenir et références ESC/AHA/EACVI.
 */
@Composable
fun ToggleableClinicalListCard(
    badge: String,
    title: String,
    subtitle: String,
    liveMetricBadge: String? = null,
    isMetricAlert: Boolean = false,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val ref = remember(badge, title) {
        CardiologySuperAppEncyclopedia.lookupClinicalReference(badge, title)
    }
    val cardioColors = CardioTheme.colors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = cardioColors.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 44.dp)
                    .background(accentColor, RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = cardioColors.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Ouvrir ↗",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }

    if (expanded) {
        DedicatedClinicalToolWindowDialog(
            badge = badge,
            title = title,
            subtitle = subtitle,
            liveMetricBadge = liveMetricBadge,
            isMetricAlert = isMetricAlert,
            accentColor = accentColor,
            onDismiss = onToggle,
            content = content
        )
    }
}

/**
 * Composant d'Algorithme Décisionnel ESC / EACVI / ASE structuré étape par étape (100% vectoriel, sans image).
 */
@Composable
private fun EchoDecisionTreeCard(
    algorithmTitle: String,
    guidelineSource: String,
    steps: List<EchoDecisionStep>
) {
    var expandedSteps by remember { mutableStateOf(false) }
    val cardioColors = CardioTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, cardioColors.cardBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(cardioColors.headerGradientStart, cardioColors.headerGradientEnd)
                        )
                    )
                    .clickable { expandedSteps = !expandedSteps }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccountTree,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = algorithmTitle,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$guidelineSource • ${steps.size} étapes détaillées",
                        fontSize = 10.5.sp,
                        color = Color(0xFF93C5FD)
                    )
                }
                Icon(
                    imageVector = if (expandedSteps) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (expandedSteps) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                steps.forEach { step ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (step.isAlert) cardioColors.criticalContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (step.isAlert) cardioColors.critical.copy(alpha = 0.35f) else cardioColors.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (step.isAlert) cardioColors.criticalContainer else cardioColors.infoContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = step.stepNumber,
                                    color = if (step.isAlert) cardioColors.critical else cardioColors.info,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = step.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (step.thresholdBadge.isNotBlank()) {
                                    Surface(
                                        color = if (step.isAlert) cardioColors.criticalContainer else cardioColors.infoContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = step.thresholdBadge,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (step.isAlert) cardioColors.critical else cardioColors.info,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = step.detail,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.5.sp
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

/**
 * Hub interactif de référence, d'algorithmes décisionnels ESC/EACVI/ASE et de scores échocardiographiques.
 * Sans aucune image statique : 100% axé sur les algorithmes décisionnels étape par étape et les calculateurs interactifs.
 */
@Composable
fun EchoCardiopathyGuideContent() {
    var selectedTab by remember { mutableStateOf(EchoCardiopathyTab.ALL) }
    var searchQuery by remember { mutableStateOf("") }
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

    val allIds = listOf(
        "AS", "MS", "AR_MR", "TR_RV",
        "PROSTH_AV", "PROSTH_MV",
        "RCM_CP", "DIASTOLIC",
        "HCM", "AMYLOID", "DCM_ARVC_LVNC",
        "PH_ESC", "AORTA_DISSECTION", "MASSES_QPQS",
        "EMERGENCIES", "HEMODYNAMICS"
    )

    val cardioColors = CardioTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardioColors.headerGradientStart),
            border = BorderStroke(1.dp, cardioColors.cardBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Guides Écho (ESC / EACVI)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "16 GUIDES",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Rechercher (RAC, PISA, HTAP, Amylose…)",
                            fontSize = 13.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Filtres par Catégorie
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EchoCardiopathyTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = tab },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.MonitorHeart,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    },
                    label = { Text(tab.title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Accès Rapide aux Calculateurs Écho Spécifiques
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, cardioColors.cardBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Calculateurs & Scores Écho Directs (1 Clic) :",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickCalcs = listOf(
                        Triple("RAC Continuité", "AS", EchoCardiopathyTab.NATIVE_VALVES),
                        Triple("Wilkins RM", "MS", EchoCardiopathyTab.NATIVE_VALVES),
                        Triple("PISA IM / IA", "AR_MR", EchoCardiopathyTab.NATIVE_VALVES),
                        Triple("TRI-SCORE IT", "TR_RV", EchoCardiopathyTab.NATIVE_VALVES),
                        Triple("Couplage VD-AP", "PH_ESC", EchoCardiopathyTab.PULMONARY_HTN_RV),
                        Triple("Diastologie E/e'", "DIASTOLIC", EchoCardiopathyTab.RCM_VS_CP),
                        Triple("Shunt Qp/Qs", "MASSES_QPQS", EchoCardiopathyTab.MASSES_SHUNTS),
                        Triple("Swan-Ganz Doppler", "HEMODYNAMICS", EchoCardiopathyTab.ACUTE_EMERGENCIES)
                    )
                    quickCalcs.forEach { (calcLabel, cardId, tab) ->
                        Surface(
                            modifier = Modifier.clickable {
                                selectedTab = tab
                                searchQuery = ""
                                if (cardId !in expandedIds) expandedIds.add(cardId)
                            },
                            color = if (isOpen(cardId)) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (isOpen(cardId)) MaterialTheme.colorScheme.primary else cardioColors.cardBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "📐 $calcLabel",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOpen(cardId)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        fun matchesFilter(tab: EchoCardiopathyTab, keywords: String): Boolean {
            val tabOk = selectedTab == EchoCardiopathyTab.ALL || selectedTab == tab
            val queryOk = searchQuery.isBlank() || keywords.contains(searchQuery, ignoreCase = true)
            return tabOk && queryOk
        }

        if (matchesFilter(EchoCardiopathyTab.NATIVE_VALVES, "Aortic Stenosis AS Sténose Aortique RAC Bas Débit Bas Gradient LFLG AVA Vmax Dobutamine Calcium Continuité DVI")) {
            AorticStenosisToggleCard(expanded = isOpen("AS"), onToggle = { toggle("AS") })
        }

        if (matchesFilter(EchoCardiopathyTab.NATIVE_VALVES, "Mitral Stenosis MS Rétrécissement Mitral RM Wilkins Cormier Commissurotomie Valvuloplastie MVA PHT")) {
            MitralStenosisWilkinsToggleCard(expanded = isOpen("MS"), onToggle = { toggle("MS") })
        }

        if (matchesFilter(EchoCardiopathyTab.NATIVE_VALVES, "Aortic Regurgitation AR Mitral Regurgitation MR Insuffisance Aortique Mitrale PISA EROA SOR Vena Contracta Carpentier Prolapsus COAPT")) {
            AorticAndMitralRegurgToggleCard(expanded = isOpen("AR_MR"), onToggle = { toggle("AR_MR") })
        }

        if (matchesFilter(EchoCardiopathyTab.NATIVE_VALVES, "Tricuspid Regurgitation TR Insuffisance Tricuspide IT Massive Torrentielle TRI-SCORE PAPS POD VCI TAPSE")) {
            TricuspidRegurgToggleCard(expanded = isOpen("TR_RV"), onToggle = { toggle("TR_RV") })
        }

        if (matchesFilter(EchoCardiopathyTab.PROSTHETIC_VALVES, "Prosthetic Aortic Valve Prothèse Aortique TAVI SAVR PPM Mismatch Sténose Thrombose Pannus DVI Temps Accélération")) {
            ProstheticAorticToggleCard(expanded = isOpen("PROSTH_AV"), onToggle = { toggle("PROSTH_AV") })
        }

        if (matchesFilter(EchoCardiopathyTab.PROSTHETIC_VALVES, "Prosthetic Mitral Valve Prothèse Mitrale Paravalvular Leak PVL Déhiscence Bascule Hémolyse")) {
            ProstheticMitralAndPvlToggleCard(expanded = isOpen("PROSTH_MV"), onToggle = { toggle("PROSTH_MV") })
        }

        if (matchesFilter(EchoCardiopathyTab.RCM_VS_CP, "Restrictive Cardiomyopathy RCM CMR Constrictive Pericarditis Péricardite Constrictive CP Mayo Annulus Reversus Rebond Septal Veine Hépatique")) {
            RestrictiveVsConstrictiveToggleCard(expanded = isOpen("RCM_CP"), onToggle = { toggle("RCM_CP") })
        }

        if (matchesFilter(EchoCardiopathyTab.RCM_VS_CP, "Diastolic Dysfunction Fonction Diastolique Pression Remplissage Pcap E/e' E/A LAVI Vmax IT HFpEF")) {
            DiastolicFunctionToggleCard(expanded = isOpen("DIASTOLIC"), onToggle = { toggle("DIASTOLIC") })
        }

        if (matchesFilter(EchoCardiopathyTab.CARDIOMYOPATHIES, "Hypertrophic Cardiomyopathy HCM CMH CMHO SAM Obstruction Chambre Chasse Valsalva Mavacamten Mort Subite SCD")) {
            HcmToggleCard(expanded = isOpen("HCM"), onToggle = { toggle("HCM") })
        }

        if (matchesFilter(EchoCardiopathyTab.CARDIOMYOPATHIES, "Cardiac Amyloidosis Amylose Cardiaque ATTR AL IWT Score Apical Sparing Cherry on Top 5-5-5 Scintigraphie")) {
            AmyloidosisToggleCard(expanded = isOpen("AMYLOID"), onToggle = { toggle("AMYLOID") })
        }

        if (matchesFilter(EchoCardiopathyTab.CARDIOMYOPATHIES, "Dilated Cardiomyopathy DCM CMD ARVC DVDA Task Force Takotsubo Non-Compaction LVNC Jenni")) {
            DcmArvcLvncToggleCard(expanded = isOpen("DCM_ARVC_LVNC"), onToggle = { toggle("DCM_ARVC_LVNC") })
        }

        if (matchesFilter(EchoCardiopathyTab.PULMONARY_HTN_RV, "Hypertension Pulmonaire HTAP TRV PAPS TAPSE Couplage VD Chemla Pré-capillaire Post-capillaire Encoche PAT")) {
            PulmonaryHypertensionToggleCard(expanded = isOpen("PH_ESC"), onToggle = { toggle("PH_ESC") })
        }

        if (matchesFilter(EchoCardiopathyTab.AORTA_SYNDROMES, "Aorte Dissection Aortique Type A Type B Valsalva Bicuspidie Marfan Svensson ADD-RS")) {
            AortaAndDissectionToggleCard(expanded = isOpen("AORTA_DISSECTION"), onToggle = { toggle("AORTA_DISSECTION") })
        }

        if (matchesFilter(EchoCardiopathyTab.MASSES_SHUNTS, "Masses Cardiaques Myxome Fibroélastome Thrombus Végétation Endocardite Shunt CIA CIV FOP Épreuve Bulles Qp Qs")) {
            MassesAndShuntsToggleCard(expanded = isOpen("MASSES_QPQS"), onToggle = { toggle("MASSES_QPQS") })
        }

        if (matchesFilter(EchoCardiopathyTab.ACUTE_EMERGENCIES, "Tamponnade Cardiaque Halpern Épanchement Péricardique Embolie Pulmonaire EP McConnell 60/60 Rupture Septale Piliers")) {
            AcuteEmergenciesToggleCard(expanded = isOpen("EMERGENCIES"), onToggle = { toggle("EMERGENCIES") })
        }

        if (matchesFilter(EchoCardiopathyTab.ACUTE_EMERGENCIES, "Hémodynamique Doppler Volume Éjection Débit Cardiaque Index Cardiaque ITV Chambre Chasse Nagueh Pcap RVS Choc")) {
            DopplerHemodynamicsToggleCard(expanded = isOpen("HEMODYNAMICS"), onToggle = { toggle("HEMODYNAMICS") })
        }
    }
}

// =============================================================================================
// 16 MODULES D'ALGORITHMES DÉCISIONNELS & SCORES ÉCHOGRAPHIQUES INTERACTIFS (SANS IMAGES)
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AorticStenosisToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var lvotDiamCmText by remember { mutableStateOf("2.1") }
    var lvotVtiCmText by remember { mutableStateOf("21") }
    var aoVtiCmText by remember { mutableStateOf("92") }
    var asVmaxText by remember { mutableStateOf("4.2") }
    var asMeanGradText by remember { mutableStateOf("44") }
    var bsaText by remember { mutableStateOf("1.85") }
    var asLvefText by remember { mutableStateOf("55") }

    val lvotD = (lvotDiamCmText.toFloatOrNull() ?: 2.1f).coerceAtLeast(0.8f)
    val lvotVti = (lvotVtiCmText.toFloatOrNull() ?: 21f).coerceAtLeast(1f)
    val aoVti = (aoVtiCmText.toFloatOrNull() ?: 92f).coerceAtLeast(5f)
    val vmax = asVmaxText.toFloatOrNull() ?: 0f
    val meanGrad = asMeanGradText.toFloatOrNull() ?: 0f
    val bsa = (bsaText.toFloatOrNull() ?: 1.85f).coerceAtLeast(0.8f)
    val lvef = asLvefText.toFloatOrNull() ?: 55f

    val lvotArea = (PI.toFloat() * (lvotD / 2f) * (lvotD / 2f))
    val strokeVolMl = lvotArea * lvotVti
    val svi = strokeVolMl / bsa
    val calcAva = (strokeVolMl / aoVti)
    val dvi = lvotVti / aoVti

    val (asDiagnosis, asShortBadge, asHighRisk) = when {
        calcAva <= 1.0f && (vmax >= 4.0f || meanGrad >= 40f) ->
            Triple(
                "STÉNOSE AORTIQUE SÉVÈRE À HAUT GRADIENT (SVA = ${"%.2f".format(calcAva)} cm², DVI = ${"%.2f".format(dvi)}, VESi = ${"%.0f".format(svi)} mL/m², Vmax ≥ 4,0 m/s ou Grad Moyen ≥ 40 mmHg) → Indication Classe I ESC de remplacement valvulaire (TAVI / Chirurgie) si symptomatique ou FEVG < 50%.",
                "SVA ${"%.2f".format(calcAva)} cm² • Haut Grad",
                true
            )
        calcAva <= 1.0f && meanGrad < 40f && lvef < 50f && svi <= 35f ->
            Triple(
                "RAC SÉVÈRE BAS DÉBIT, BAS GRADIENT CLASSIQUE (SVA = ${"%.2f".format(calcAva)} cm², Grad < 40 mmHg, FEVG < 50%, VESi = ${"%.0f".format(svi)} mL/m²) → Écho Dobutamine faible dose : Vrai RAC Sévère si SVA reste ≤ 1,0 cm² avec Vmax ≥ 4,0 m/s ; Pseudo-Sévère si SVA > 1,0 cm².",
                "RAC LFLG Classique",
                true
            )
        calcAva <= 1.0f && meanGrad < 40f && lvef >= 50f && svi <= 35f ->
            Triple(
                "RAC SÉVÈRE BAS DÉBIT, BAS GRADIENT PARADOXAL (SVA = ${"%.2f".format(calcAva)} cm², Grad < 40 mmHg, FEVG ≥ 50%, VESi = ${"%.0f".format(svi)} mL/m²) → Confirmer par Score Calcique Aortique au Scanner (Sévère si ≥ 2000 UA Homme / ≥ 1200 UA Femme).",
                "RAC LFLG Paradoxal",
                true
            )
        calcAva in 1.01f..1.5f || meanGrad in 20f..39.9f ->
            Triple(
                "STÉNOSE AORTIQUE MODÉRÉE (SVA = ${"%.2f".format(calcAva)} cm², DVI = ${"%.2f".format(dvi)}, Grad Moyen 20–39 mmHg).",
                "RAC Modéré (${"%.2f".format(calcAva)} cm²)",
                false
            )
        else ->
            Triple(
                "STÉNOSE AORTIQUE MINIME OU VALVE NORMALE (SVA = ${"%.2f".format(calcAva)} cm² > 1,5 cm², DVI = ${"%.2f".format(dvi)}).",
                "Normal (${"%.2f".format(calcAva)} cm²)",
                false
            )
    }

    ToggleableClinicalListCard(
        badge = "VALVES #1 • RAC",
        title = "Sténose Aortique (RAC) : Équation de Continuité & Algorithme ESC",
        subtitle = "Calculateur SVA, DVI, VESi + Algorithme décisionnel Haut Gradient vs Bas Débit Classique / Paradoxal",
        liveMetricBadge = asShortBadge,
        isMetricAlert = asHighRisk,
        accentColor = EchoRed,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme Décisionnel ESC / EACVI de la Sténose Aortique",
            guidelineSource = "ESC Valvular Heart Disease Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Doppler Continu Multi-Fenêtres (Apical 5C, Parasternale Droite)", "Si Vmax ≥ 4,0 m/s ou Gradient Moyen ≥ 40 mmHg avec SVA ≤ 1,0 cm² → RAC Sévère à Haut Gradient confirmé (sauf état hyperdynamique réversible).", "Vmax ≥ 4 m/s • GM ≥ 40", true),
                EchoDecisionStep("2", "Discordance : SVA ≤ 1,0 cm² MAIS Gradient Moyen < 40 mmHg", "Vérifier l'absence d'erreur de mesure du diamètre CCVG, calculer l'Indice de Perméabilité (DVI < 0,25) et calculer le Volume d'Éjection Systolique Indexé (VESi).", "DVI < 0,25 • VESi ≤ 35", false),
                EchoDecisionStep("3", "Bas Débit (VESi ≤ 35 mL/m²) avec FEVG < 50% (LFLG Classique)", "Réaliser une Écho Dobutamine faible dose (jusqu'à 20 µg/kg/min) : Si réserve contractile (hausse VES ≥ 20%) et SVA reste ≤ 1,0 cm² → Vrai RAC Sévère (TAVI/SAVR Classe I).", "Écho Dobutamine", true),
                EchoDecisionStep("4", "Bas Débit (VESi ≤ 35 mL/m²) avec FEVG ≥ 50% (LFLG Paradoxal)", "Réaliser un Score Calcique Valvulaire Aortique par TDM sans injection : RAC Sévère très probable si ≥ 2000 UA (Homme) ou ≥ 1200 UA (Femme).", "Ca-Score ≥ 2000 / 1200", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur d'Équation de Continuité (SVA, DVI & VESi) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 2, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Diam CCVG (cm)", lvotDiamCmText, { lvotDiamCmText = it }, Modifier.weight(1f))
            EchoNumericInput("ITV CCVG (cm)", lvotVtiCmText, { lvotVtiCmText = it }, Modifier.weight(1f))
            EchoNumericInput("ITV Ao (cm)", aoVtiCmText, { aoVtiCmText = it }, Modifier.weight(1f))
            EchoNumericInput("Vmax Ao (m/s)", asVmaxText, { asVmaxText = it }, Modifier.weight(1f))
            EchoNumericInput("Grad Moy (mmHg)", asMeanGradText, { asMeanGradText = it }, Modifier.weight(1f))
            EchoNumericInput("SC (m²)", bsaText, { bsaText = it }, Modifier.weight(1f))
            EchoNumericInput("FEVG (%)", asLvefText, { asLvefText = it }, Modifier.weight(1f))
        }
        DiagnosticVerdictBox(
            verdict = "SVA = ${"%.2f".format(calcAva)} cm² (${"%.2f".format(calcAva / bsa)} cm²/m²) • DVI = ${"%.2f".format(dvi)} • VES = ${"%.0f".format(strokeVolMl)} mL (VESi = ${"%.0f".format(svi)} mL/m²)\n$asDiagnosis",
            isAlert = asHighRisk
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MitralStenosisWilkinsToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var phtMsText by remember { mutableStateOf("185") }
    var meanGradMmHgText by remember { mutableStateOf("11") }
    var wilkinsMobility by remember { mutableIntStateOf(2) }
    var wilkinsThickening by remember { mutableIntStateOf(2) }
    var wilkinsCalcification by remember { mutableIntStateOf(1) }
    var wilkinsSubvalvular by remember { mutableIntStateOf(2) }
    val wilkinsTotal = wilkinsMobility + wilkinsThickening + wilkinsCalcification + wilkinsSubvalvular

    val pht = (phtMsText.toFloatOrNull() ?: 185f).coerceAtLeast(30f)
    val mvaByPht = 220f / pht
    val meanGrad = meanGradMmHgText.toFloatOrNull() ?: 11f
    val cormierGroup = when {
        wilkinsMobility <= 2 && wilkinsCalcification == 1 && wilkinsSubvalvular <= 2 -> "Groupe 1 de Cormier (Valve souple non calcifiée, appareil sous-valvulaire peu remanié)"
        wilkinsCalcification <= 2 && wilkinsSubvalvular >= 3 -> "Groupe 2 de Cormier (Valve souple mais cordages épaissis et raccourcis < 10 mm)"
        else -> "Groupe 3 de Cormier (Calcification valvulaire mitrale quelle que soit l'atteinte sous-valvulaire)"
    }

    ToggleableClinicalListCard(
        badge = "VALVES #2 • RM",
        title = "Rétrécissement Mitral (RM) : Score de Wilkins, Cormier & Surface PHT",
        subtitle = "Calculateur Surface Mitrale (220/PHT), Score de Wilkins (4–16), Score de Cormier & Algorithme CMP",
        liveMetricBadge = "SM ${"%.2f".format(mvaByPht)} cm² • Wilkins $wilkinsTotal/16",
        isMetricAlert = mvaByPht <= 1.5f || wilkinsTotal > 8,
        accentColor = EchoBlue,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ESC de Prise en Charge du Rétrécissement Mitral",
            guidelineSource = "ESC Valvular Guidelines • Indication de Commissurotomie Mitrale Percutanée (CMP)",
            steps = listOf(
                EchoDecisionStep("1", "Quantifier la Sévérité Anatomique (Planimétrie 2D/3D & PHT)", "Surface Mitrale ≤ 1,5 cm² (RM cliniquement significatif / serré) ; très serré si ≤ 1,0 cm² (PHT ≥ 150–220 ms, Gradient moyen > 5–10 mmHg).", "SM ≤ 1,5 cm²", true),
                EchoDecisionStep("2", "Éliminer les Contre-Indications Absolues à la CMP au Ballon", "Contre-indications : Thrombus de l'OG/auricule gauche à l'ETO, Insuffisance Mitrale > minime (Grade ≥ 2/4), calcification sévère bicommissurale, absence de fusion commissurale.", "ETO pré-CMP", false),
                EchoDecisionStep("3", "Évaluer l'Anatomie Valvulaire (Score de Wilkins & Score de Cormier)", "Score de Wilkins ≤ 8/16 (et Cormier 1–2) → Anatomie Favorable pour CMP (Classe I chez symptomatique ou asymptomatique à haut risque thromboembolique / PAPs > 50 mmHg).", "Wilkins ≤ 8/16", false),
                EchoDecisionStep("4", "Score de Wilkins > 8/16 ou Calcifications Commissurales", "Discuter Remplacement Valvulaire Mitral (RVM) chirurgical ou CMP prudente si contre-indication opératoire.", "Wilkins > 8 → Chirurgie", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur de Surface Mitrale par PHT (Formule de Hatle = 220 / PHT) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("PHT Mitral (ms)", phtMsText, { phtMsText = it }, Modifier.weight(1f))
            EchoNumericInput("Gradient Moyen (mmHg)", meanGradMmHgText, { meanGradMmHgText = it }, Modifier.weight(1f))
        }
        Text("Score Échocardiographique de Wilkins (1 à 4 points par item) :", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = EchoNavy)
        WilkinsStepSelector("1. Mobilité des Feuillets", wilkinsMobility) { wilkinsMobility = it }
        WilkinsStepSelector("2. Épaississement Valvulaire", wilkinsThickening) { wilkinsThickening = it }
        WilkinsStepSelector("3. Calcifications Valvulaires", wilkinsCalcification) { wilkinsCalcification = it }
        WilkinsStepSelector("4. Appareil Sous-Valvulaire", wilkinsSubvalvular) { wilkinsSubvalvular = it }
        DiagnosticVerdictBox(
            verdict = "Surface Mitrale (220/PHT) = ${"%.2f".format(mvaByPht)} cm² (Grad Moyen ${"%.0f".format(meanGrad)} mmHg) • $cormierGroup\nScore de Wilkins : $wilkinsTotal / 16 → " + when {
                wilkinsTotal <= 8 -> "Anatomie FAVORABLE pour Commissurotomie Mitrale Percutanée (CMP)."
                wilkinsTotal in 9..11 -> "Anatomie INTERMÉDIAIRE — évaluer la symétrie des commissures et l'ETO."
                else -> "Anatomie DÉFAVORABLE (≥ 12) → Remplacement Valvulaire Mitral (RVM) chirurgical."
            },
            isAlert = mvaByPht <= 1.5f || wilkinsTotal > 8
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AorticAndMitralRegurgToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var pisaRadiusMmText by remember { mutableStateOf("9.5") }
    var aliasingVelCmSText by remember { mutableStateOf("38") }
    var regurgVmaxCmSText by remember { mutableStateOf("500") }
    var regurgVtiCmText by remember { mutableStateOf("155") }

    val rCm = ((pisaRadiusMmText.toFloatOrNull() ?: 9.5f) / 10f).coerceAtLeast(0.1f)
    val va = (aliasingVelCmSText.toFloatOrNull() ?: 38f).coerceAtLeast(10f)
    val vmax = (regurgVmaxCmSText.toFloatOrNull() ?: 500f).coerceAtLeast(100f)
    val vti = (regurgVtiCmText.toFloatOrNull() ?: 155f).coerceAtLeast(20f)

    val flowRateMlS = 2f * PI.toFloat() * rCm * rCm * va
    val eroaCm2 = flowRateMlS / vmax
    val eroaMm2 = eroaCm2 * 100f
    val regurgVolMl = eroaCm2 * vti

    val isSevereMr = eroaMm2 >= 40f || regurgVolMl >= 60f
    val isSevereAr = eroaMm2 >= 30f && regurgVolMl >= 60f

    ToggleableClinicalListCard(
        badge = "VALVES #3 • PISA IA/IM",
        title = "Insuffisance Aortique & Mitrale : Calculateur PISA (SOR / VR) & Algorithme",
        subtitle = "Calculateur quantitatif PISA en direct (SOR mm², Volume Régurgité mL) + Classification de Carpentier & COAPT",
        liveMetricBadge = "SOR ${"%.0f".format(eroaMm2)} mm² • VR ${"%.0f".format(regurgVolMl)} mL",
        isMetricAlert = isSevereMr || isSevereAr,
        accentColor = EchoTeal,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme Quantitatif ESC / EACVI des Régurgitations (IA & IM)",
            guidelineSource = "ESC Valvular Guidelines • Critères Multiparamétriques & Carpentier",
            steps = listOf(
                EchoDecisionStep("1", "Insuffisance Aortique (IA) Sévère — Seuils & Chirurgie", "VC > 6 mm, PHT < 200 ms, Reflux holodiastolique aorte descendante (V télédiastolique > 20 cm/s), SOR ≥ 30 mm², VR ≥ 60 mL. Chirurgie Classe I si symptomatique, FEVG ≤ 50% ou DTSVG > 50 mm (> 25 mm/m²).", "SOR ≥ 30 mm² • VR ≥ 60 mL", true),
                EchoDecisionStep("2", "IM Primaire (Organique) Sévère — Plastie Mitrale", "VC ≥ 7 mm, SOR ≥ 40 mm², VR ≥ 60 mL, Inversion systolique veines pulmonaires. Plastie chirurgicale Classe I si symptomatique, FEVG ≤ 60%, DTSVG ≥ 40 mm, FA ou PAPs > 50 mmHg.", "SOR ≥ 40 mm² • DTSVG ≥ 40", true),
                EchoDecisionStep("3", "IM Secondaire (Fonctionnelle) — Traitement Médical Optimal + TEER (MitraClip)", "Après quadrithérapie IC maximale ± CRT : TEER percutané indiqué si profil COAPT (FEVG 20–50%, DTSVG ≤ 70 mm, PAPs ≤ 70 mmHg, absence de dysfonction VD sévère).", "Critères COAPT", false),
                EchoDecisionStep("4", "Classification Mécanistique de Carpentier", "Type I : Jeu normal (dilatation annulaire / perforation) • Type II : Jeu exagéré (prolapsus / rupture cordage) • Type IIIa : Restriction systolo-diastolique (rhumatisme) • Type IIIb : Restriction systolique (ischémique/CMD).", "Carpentier I / II / III", false)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur PISA Quantitatif (Valable pour IM et IA) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 2, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Rayon PISA (mm)", pisaRadiusMmText, { pisaRadiusMmText = it }, Modifier.weight(1f))
            EchoNumericInput("Vitesse Nyquist Va (cm/s)", aliasingVelCmSText, { aliasingVelCmSText = it }, Modifier.weight(1f))
            EchoNumericInput("Vmax Jet (cm/s)", regurgVmaxCmSText, { regurgVmaxCmSText = it }, Modifier.weight(1f))
            EchoNumericInput("ITV Jet (cm)", regurgVtiCmText, { regurgVtiCmText = it }, Modifier.weight(1f))
        }
        DiagnosticVerdictBox(
            verdict = "Débit Instantané = ${"%.0f".format(flowRateMlS)} mL/s • SOR (EROA) = ${"%.0f".format(eroaMm2)} mm² (${"%.2f".format(eroaCm2)} cm²) • Volume Régurgité (VR) = ${"%.0f".format(regurgVolMl)} mL\n" +
                when {
                    eroaMm2 >= 40f && regurgVolMl >= 60f -> "FUITE SÉVÈRE CONFIRMÉE (IM Sévère : SOR ≥ 40 mm² & VR ≥ 60 mL ; IA Sévère : SOR ≥ 30 mm² & VR ≥ 60 mL)."
                    eroaMm2 >= 30f && regurgVolMl >= 60f -> "IA SÉVÈRE (SOR ≥ 30 mm² & VR ≥ 60 mL) ou IM Modérée à Sévère."
                    eroaMm2 >= 20f -> "Régurgitation Modérée (Grade 2/4)."
                    else -> "Régurgitation Minime (Grade 1/4)."
                },
            isAlert = isSevereMr || isSevereAr
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TricuspidRegurgToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var trVcMmText by remember { mutableStateOf("15") }
    var trEroaMm2Text by remember { mutableStateOf("64") }
    var trRegurgVolMlText by remember { mutableStateOf("62") }

    // TRI-SCORE (0-12 pts) for isolated tricuspid surgery mortality risk
    var triAgeGe70 by remember { mutableStateOf(true) }
    var triNyha34 by remember { mutableStateOf(true) }
    var triRightHeartSigns by remember { mutableStateOf(true) }
    var triFurosemideGe125 by remember { mutableStateOf(false) }
    var triEgfrLt30 by remember { mutableStateOf(false) }
    var triBilirubinElevated by remember { mutableStateOf(false) }
    var triLvefLt60 by remember { mutableStateOf(false) }
    var triModSevRvDysfunction by remember { mutableStateOf(true) }

    val vc = trVcMmText.toFloatOrNull() ?: 15f
    val eroa = trEroaMm2Text.toFloatOrNull() ?: 64f
    val rVol = trRegurgVolMlText.toFloatOrNull() ?: 62f

    val trGrade = when {
        vc >= 21f || eroa >= 80f || rVol >= 75f -> "GRADE 5/5 — IT TORRENTIELLE (VC ≥ 21 mm, SOR ≥ 80 mm², VR ≥ 75 mL)"
        vc >= 14f || eroa >= 60f || rVol >= 60f -> "GRADE 4/5 — IT MASSIVE (VC 14–20 mm, SOR 60–79 mm², VR 60–74 mL)"
        vc >= 7f || eroa >= 40f || rVol >= 45f -> "GRADE 3/5 — IT SÉVÈRE (VC 7–13 mm, SOR 40–59 mm², VR 45–59 mL)"
        vc >= 3f || eroa >= 20f -> "GRADE 2/5 — IT MODÉRÉE"
        else -> "GRADE 1/5 — IT MINIME"
    }

    val triScore = (if (triAgeGe70) 1 else 0) +
        (if (triNyha34) 1 else 0) +
        (if (triRightHeartSigns) 2 else 0) +
        (if (triFurosemideGe125) 2 else 0) +
        (if (triEgfrLt30) 2 else 0) +
        (if (triBilirubinElevated) 2 else 0) +
        (if (triLvefLt60) 1 else 0) +
        (if (triModSevRvDysfunction) 1 else 0)

    val triMortality = when (triScore) {
        0 -> "1%"; 1 -> "2%"; 2 -> "3%"; 3 -> "5%"; 4 -> "8%"; 5 -> "14%"; 6 -> "22%"; 7 -> "34%"; 8 -> "48%"; else -> "≥ 65%"
    }

    ToggleableClinicalListCard(
        badge = "VALVES #4 • IT & TRI-SCORE",
        title = "Insuffisance Tricuspide (5 Grades) & Calculateur TRI-SCORE",
        subtitle = "Gradation en 5 stades (Sévère, Massive, Torrentielle) + Score TRI-SCORE (0–12 pts) de risque chirurgical",
        liveMetricBadge = "TRI-SCORE $triScore/12 ($triMortality)",
        isMetricAlert = vc >= 7f || triScore >= 6,
        accentColor = EchoBlue,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ESC / EACVI de l'IT en 5 Grades & Stratégie Interventionnelle",
            guidelineSource = "ESC Valvular Guidelines & Dreyfus TRI-SCORE",
            steps = listOf(
                EchoDecisionStep("1", "Quantifier l'IT sur l'Échelle en 5 Grades (VC, SOR PISA, VR)", "Sévère : VC 7–13 mm, SOR 40–59 mm² • Massive : VC 14–20 mm, SOR 60–79 mm² • Torrentielle : VC ≥ 21 mm, SOR ≥ 80 mm² + inversion systolique veines sus-hépatiques.", "Échelle 5 Grades", true),
                EchoDecisionStep("2", "Chirurgie Valvulaire Gauche Concomitante", "Annuloplastie tricuspide recommandée si IT sévère (Classe I) OU IT minime/modérée avec dilatation annulaire télédiastolique ≥ 40 mm (> 21 mm/m² en 4C) (Classe IIa).", "Anneau ≥ 40 mm", false),
                EchoDecisionStep("3", "IT Sévère Isolée — Calculer le TRI-SCORE (0 à 12 points)", "TRI-SCORE ≤ 3 (Faible risque ≤ 5%) : Chirurgie tricuspide isolée précoce avant défaillance VD • TRI-SCORE 4–5 (Intermédiaire) : Discuter réparation transcathéter (TriClip) vs chirurgie • TRI-SCORE ≥ 6 (Haut risque ≥ 22%) : Privilégier réparation percutanée TTVI.", "TRI-SCORE 0–12", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("1. Calculateur de Grade d'IT (Échelle EACVI en 5 Grades) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Vena Contracta (mm)", trVcMmText, { trVcMmText = it }, Modifier.weight(1f))
            EchoNumericInput("SOR PISA (mm²)", trEroaMm2Text, { trEroaMm2Text = it }, Modifier.weight(1f))
            EchoNumericInput("Vol Régurgité (mL)", trRegurgVolMlText, { trRegurgVolMlText = it }, Modifier.weight(1f))
        }
        Text("2. Score TRI-SCORE de Mortalité Hospitalière (Chirurgie Tricuspide Isolée) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        EchoCheckItem("Âge ≥ 70 ans (+1 pt)", triAgeGe70) { triAgeGe70 = it }
        EchoCheckItem("Classe fonctionnelle NYHA III ou IV (+1 pt)", triNyha34) { triNyha34 = it }
        EchoCheckItem("Signes cliniques d'insuffisance cardiaque droite (turgescence jugulaire, ascite, OMI) (+2 pts)", triRightHeartSigns) { triRightHeartSigns = it }
        EchoCheckItem("Dose quotidienne de Furosémide ≥ 125 mg/j (+2 pts)", triFurosemideGe125) { triFurosemideGe125 = it }
        EchoCheckItem("DFGe < 30 mL/min (+2 pts)", triEgfrLt30) { triEgfrLt30 = it }
        EchoCheckItem("Bilirubine totale élevée (+2 pts)", triBilirubinElevated) { triBilirubinElevated = it }
        EchoCheckItem("FEVG < 60% (+1 pt)", triLvefLt60) { triLvefLt60 = it }
        EchoCheckItem("Dysfonction VD modérée à sévère (TAPSE < 17 mm ou S' < 9,5 cm/s) (+1 pt)", triModSevRvDysfunction) { triModSevRvDysfunction = it }
        DiagnosticVerdictBox(
            verdict = "$trGrade\nTRI-SCORE : $triScore / 12 pts → Mortalité chirurgicale prédite : $triMortality (" +
                if (triScore >= 6) "Risque chirurgical prohibitif → Privilégier réparation percutanée bord-à-bord TriClip / TTVI)"
                else "Risque chirurgical acceptable → Ne pas retarder l'intervention)",
            isAlert = vc >= 7f || triScore >= 6
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProstheticAorticToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var pvVmaxText by remember { mutableStateOf("3.4") }
    var pvMeanGradText by remember { mutableStateOf("28") }
    var pvDviText by remember { mutableStateOf("0.28") }
    var pvAtText by remember { mutableStateOf("92") }
    var pvEoaiText by remember { mutableStateOf("0.62") }

    val vmax = pvVmaxText.toFloatOrNull() ?: 0f
    val meanGrad = pvMeanGradText.toFloatOrNull() ?: 0f
    val dvi = pvDviText.toFloatOrNull() ?: 0.40f
    val accelTime = pvAtText.toFloatOrNull() ?: 80f
    val eoai = pvEoaiText.toFloatOrNull() ?: 1.0f

    val (pvVerdict, pvShortBadge, pvAlert) = when {
        vmax < 3.0f && meanGrad < 20f && dvi >= 0.35f ->
            Triple(
                "FONCTION NORMALE de la Prothèse Aortique (Vmax < 3,0 m/s, Gradient Moyen < 20 mmHg, DVI ≥ 0,35, Temps d'Accélération AT < 100 ms).",
                "Prothèse Normale",
                false
            )
        (vmax >= 3.0f || meanGrad >= 20f) && dvi < 0.25f && accelTime > 100f ->
            Triple(
                "STÉNOSE / OBSTRUCTION PROTHÉTIQUE AORTIQUE SIGNIFICATIVE (Vmax ≥ 3,0 m/s, DVI < 0,25, AT > 100 ms avec contour arrondi télé-systolique) → Suspecter une Thrombose de Prothèse (< 90 UH au TDM) ou un Pannus Fibreux (> 145 UH) ! Réaliser ETO & Scanner cardiaque 4D.",
                "Sténose Prothèse !",
                true
            )
        (vmax >= 3.0f || meanGrad >= 20f) && dvi >= 0.25f && accelTime <= 100f && eoai <= 0.65f ->
            Triple(
                "MISMATCH PATIENT-PROTHÈSE (PPM) SÉVÈRE (Gradient élevé Vmax ≥ 3,0 m/s, mais DVI conservé ≥ 0,25 et Temps d'Accélération normal ≤ 100 ms avec Surface EOA indexée ≤ 0,65 cm²/m² [≤ 0,55 si IMC ≥ 30]).",
                "PPM Sévère",
                true
            )
        (vmax >= 3.0f || meanGrad >= 20f) && dvi >= 0.25f && accelTime <= 100f && eoai in 0.66f..0.85f ->
            Triple(
                "MISMATCH PATIENT-PROTHÈSE (PPM) MODÉRÉ (EOA indexée 0,66–0,85 cm²/m², AT normal ≤ 100 ms & DVI ≥ 0,25).",
                "PPM Modéré",
                false
            )
        else ->
            Triple(
                "DYSFONCTION PROTHÉTIQUE POSSIBLE OU ÉTAT DE DÉBIT ÉLEVÉ → Comparer la surface avec les valeurs de référence constructeur et vérifier AT (> 100 ms = obstruction).",
                "À Vérifier / Doute",
                true
            )
    }

    ToggleableClinicalListCard(
        badge = "PROTHÈSE #1 • Ao",
        title = "Prothèse Valvulaire Aortique (TAVI / SAVR) : Calculateur & Algorithme",
        subtitle = "Différenciation Prothèse Normale vs Mismatch (PPM) vs Thrombose / Pannus (DVI, AT > 100 ms, EOAi)",
        liveMetricBadge = pvShortBadge,
        isMetricAlert = pvAlert,
        accentColor = EchoPurple,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ASE / EACVI d'Exploration d'un Gradient Élevé sur Prothèse Aortique",
            guidelineSource = "ASE / EACVI Prosthetic Valve Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Gradient Moyen ≥ 20 mmHg ou Vmax ≥ 3,0 m/s (ou hausse ≥ 10 mmHg vs post-op)", "Calculer l'Indice de Perméabilité DVI (ITV_CCVG / ITV_PrAo) et mesurer le Temps d'Accélération (AT) du flux aortique.", "GM ≥ 20 • Vmax ≥ 3", true),
                EchoDecisionStep("2", "DVI < 0,25 ET Temps d'Accélération AT > 100 ms (Contour arrondi)", "Obstruction prothétique intrinsèque acquise → Réaliser ETO + Scanner 4D : Masse mobile hypoatténuante (< 90–145 UH) = Thrombose (Anticoagulation/Lyse) ; Anneau dense (> 145 UH) = Pannus (Chirurgie).", "DVI < 0,25 • AT > 100 ms", true),
                EchoDecisionStep("3", "DVI ≥ 0,25 ET Temps d'Accélération Normal ≤ 100 ms (Contour triangulaire)", "Comparer l'EOA mesurée à l'EOA de référence du modèle. Si EOAi ≤ 0,65 cm²/m² (≤ 0,55 si IMC ≥ 30) → Mismatch Patient-Prothèse (PPM) Sévère.", "EOAi ≤ 0,65 cm²/m²", false)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur Hémodynamique de Prothèse Aortique :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Vmax Pic (m/s)", pvVmaxText, { pvVmaxText = it }, Modifier.weight(1f))
            EchoNumericInput("Grad Moyen (mmHg)", pvMeanGradText, { pvMeanGradText = it }, Modifier.weight(1f))
            EchoNumericInput("DVI (ITV_CCVG/ITV_Ao)", pvDviText, { pvDviText = it }, Modifier.weight(1f))
            EchoNumericInput("Temps Accél AT (ms)", pvAtText, { pvAtText = it }, Modifier.weight(1f))
            EchoNumericInput("Surface Indexée (cm²/m²)", pvEoaiText, { pvEoaiText = it }, Modifier.weight(1f))
        }
        DiagnosticVerdictBox(verdict = pvVerdict, isAlert = pvAlert)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProstheticMitralAndPvlToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var mvMeanGradText by remember { mutableStateOf("9.5") }
    var mvPhtMsText by remember { mutableStateOf("105") }
    var mvVtiRatioText by remember { mutableStateOf("2.6") }
    var pvlCircumferencePctText by remember { mutableStateOf("18") }

    val meanGrad = mvMeanGradText.toFloatOrNull() ?: 9.5f
    val pht = mvPhtMsText.toFloatOrNull() ?: 105f
    val vtiRatio = mvVtiRatioText.toFloatOrNull() ?: 2.6f
    val pvlPct = pvlCircumferencePctText.toFloatOrNull() ?: 18f

    val (mvVerdict, mvBadge, mvAlert) = when {
        meanGrad > 10f && pht > 200f && vtiRatio > 2.5f ->
            Triple(
                "STÉNOSE / THROMBOSE PROTHÉTIQUE MITRALE SIGNIFICATIVE (Grad Moyen > 10 mmHg, PHT > 200 ms, Ratio ITV_PrVM/ITV_CCVG > 2,5) → ETO urgente + Radiocinéma de valve !",
                "Sténose PrVM !",
                true
            )
        meanGrad > 6f && vtiRatio > 2.5f && pht < 130f ->
            Triple(
                "RÉGURGITATION PROTHÉTIQUE MITRALE SÉVÈRE OCCULTE (Gradient élevé > 6 mmHg + Ratio ITV > 2,5 MAIS PHT normal/court < 130 ms) → Hyperdébit diastolique dû à une fuite intra- ou para-prothétique masquée par le cône d'ombre en ETT ! ETO indispensable.",
                "Fuite Occulte PrVM !",
                true
            )
        pvlPct >= 30f ->
            Triple(
                "FUITE PARAPROTHÉTIQUE (PVL) SÉVÈRE / DÉSINSERTION (Étendue circonférentielle ≥ 30% de l'anneau) → Rechercher hémolyse mécanique (LDH, Haptoglobine) et discuter fermeture percutanée ou réintervention.",
                "PVL Sévère (${pvlPct.toInt()}%)",
                true
            )
        else ->
            Triple(
                "PROTHÈSE MITRALE SANS OBSTRUCTION SÉVÈRE (Grad Moyen ${"%.1f".format(meanGrad)} mmHg, PHT ${"%.0f".format(pht)} ms, Ratio ITV ${"%.2f".format(vtiRatio)}, PVL ${"%.0f".format(pvlPct)}%).",
                "PrVM Stable",
                false
            )
    }

    ToggleableClinicalListCard(
        badge = "PROTHÈSE #2 • VM & PVL",
        title = "Prothèse Mitrale & Fuites Para-Prothétiques (PVL) : Calculateur & Algorithme",
        subtitle = "Calculateur PHT, Ratio ITV_PrVM/ITV_CCVG, Détection des fuites occultes & Gradation circonférentielle PVL",
        liveMetricBadge = mvBadge,
        isMetricAlert = mvAlert,
        accentColor = EchoTeal,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ASE / EACVI d'Exploration d'une Prothèse Valvulaire Mitrale",
            guidelineSource = "ASE / EACVI Prosthetic Valve Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Gradient Moyen > 5–10 mmHg ou Vmax Onde E ≥ 1,9–2,5 m/s", "Calculer le Ratio ITV_PrVM / ITV_CCVG et mesurer le PHT mitral.", "Ratio ITV > 2,2", false),
                EchoDecisionStep("2", "Ratio ITV > 2,5 AVEC PHT Allongé > 200 ms", "Obstruction / Thrombose / Pannus de la prothèse mitrale → ETO urgente + Fluoroscopie.", "PHT > 200 ms → Sténose", true),
                EchoDecisionStep("3", "Ratio ITV > 2,5 AVEC PHT Normal ou Court < 130 ms", "Régurgitation prothétique mitrale sévère (souvent masquée par l'ombre acoustique en ETT) → ETO 3D obligatoire !", "PHT < 130 ms → Fuite !", true),
                EchoDecisionStep("4", "Gradation Circonférentielle de la Fuite Paraprothétique (PVL)", "Légère < 10% • Modérée 10–29% • Sévère ≥ 30% du pourtour de l'anneau (ou bascule de prothèse > 40%).", "PVL ≥ 30% = Sévère", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur Doppler de Prothèse Mitrale & PVL :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 4, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Grad Moy (mmHg)", mvMeanGradText, { mvMeanGradText = it }, Modifier.weight(1f))
            EchoNumericInput("PHT Mitral (ms)", mvPhtMsText, { mvPhtMsText = it }, Modifier.weight(1f))
            EchoNumericInput("ITV_PrVM/ITV_CCVG", mvVtiRatioText, { mvVtiRatioText = it }, Modifier.weight(1f))
            EchoNumericInput("PVL Circonf. (%)", pvlCircumferencePctText, { pvlCircumferencePctText = it }, Modifier.weight(1f))
        }
        DiagnosticVerdictBox(verdict = mvVerdict, isAlert = mvAlert)
    }
}

@Composable
private fun RestrictiveVsConstrictiveToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var cpSeptalBounce by remember { mutableStateOf(true) }
    var cpMedialEPrimeGe9 by remember { mutableStateOf(true) }
    var cpAnnulusReversus by remember { mutableStateOf(true) }
    var cpMitralVarGt25 by remember { mutableStateOf(false) }
    var cpHepaticExpRevGe079 by remember { mutableStateOf(false) }

    var rcmMedialEPrimeLt7 by remember { mutableStateOf(false) }
    var rcmEePrimeGt15 by remember { mutableStateOf(false) }
    var rcmBiatrialEnlargement by remember { mutableStateOf(false) }
    var rcmApicalSparing by remember { mutableStateOf(false) }

    val cpScore = listOf(cpSeptalBounce, cpMedialEPrimeGe9, cpAnnulusReversus, cpMitralVarGt25, cpHepaticExpRevGe079).count { it }
    val rcmScore = listOf(rcmMedialEPrimeLt7, rcmEePrimeGt15, rcmBiatrialEnlargement, rcmApicalSparing).count { it }

    val (verdictText, shortBadge, isAlert) = when {
        cpSeptalBounce && (cpMedialEPrimeGe9 || cpHepaticExpRevGe079) ->
            Triple(
                "PÉRICARDITE CONSTRICTIVE CONFIRMÉE (Critères Mayo Clinic réunis : Bascule respiratoire du septum + e' médial ≥ 9 cm/s ou Ratio d'inversion diastolique expiratoire VSH ≥ 0,79 — Sensibilité 87%, Spécificité 91%).",
                "Constriction (PC $cpScore/5)",
                true
            )
        cpScore > rcmScore && cpScore >= 2 ->
            Triple(
                "EN FAVEUR D'UNE PÉRICARDITE CONSTRICTIVE ($cpScore signes de PC vs $rcmScore de CMR) → Confirmer par Scanner Thoracique / IRM cardiaque en respiration libre.",
                "En faveur PC ($cpScore)",
                true
            )
        rcmScore > cpScore && rcmScore >= 2 ->
            Triple(
                "EN FAVEUR D'UNE CARDIOMYOPATHIE RESTRICTIVE ($rcmScore signes de CMR vs $cpScore de PC : e' médial < 7 cm/s, E/e' > 15, dilatation biatriale) → Bilan d'Amylose Cardiaque (IFE + Chaînes légères + Scintigraphie osseuse).",
                "En faveur CMR ($rcmScore)",
                true
            )
        else ->
            Triple(
                "PHYSIOLOGIE INDÉTERMINÉE / MIXTE → Vérifier e' médial (≥ 9 cm/s oriente vers PC ; < 7 cm/s oriente vers CMR) et l'inversion expiratoire des veines sus-hépatiques.",
                "PC $cpScore vs CMR $rcmScore",
                false
            )
    }

    ToggleableClinicalListCard(
        badge = "CMR vs PC • MAYO",
        title = "Cardiomyopathie Restrictive vs Péricardite Constrictive (Score Mayo Clinic)",
        subtitle = "Algorithme en 3 étapes + Score Mayo Clinic (Rebond Septal, e' Médial ≥ 9 cm/s, Annulus Reversus, VSH ≥ 0,79)",
        liveMetricBadge = shortBadge,
        isMetricAlert = isAlert,
        accentColor = EchoPurple,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme Mayo Clinic / ASE : Péricardite Constrictive vs Restriction",
            guidelineSource = "Welch et al. Mayo Clinic Criteria / ASE Pericardial Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Étape 1 : Rechercher le Rebond Septal Respiratoire (Septal Bounce)", "Déplacement protodiastolique du septum interventriculaire vers le VG en inspiration et vers le VD en expiration (interdépendance ventriculaire).", "Rebond Septal", true),
                EchoDecisionStep("2", "Étape 2 : Vitesse Tissulaire e' Médiale (Septale) & Annulus Reversus", "• e' médial ≥ 9 cm/s ET e' médial > e' latéral (Annulus Reversus) → Péricardite Constrictive (Annulus Paradoxus : E/e' est bas !).\n• e' médial < 7 cm/s ET E/e' > 15 → Cardiomyopathie Restrictive.", "e' médial ≥ 9 vs < 7", true),
                EchoDecisionStep("3", "Étape 3 : Doppler Pulsé des Veines Sus-Hépatiques (VSH)", "• Inversion télédiastolique en EXPIRATION (Ratio Réversion/Flux antérograde ≥ 0,79) → Spécifique à 96% de la Péricardite Constrictive.\n• Inversion en INSPIRATION → Cardiomyopathie Restrictive / IT.", "VSH Exp ≥ 0,79", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Signes de Péricardite Constrictive (Critères Mayo Clinic) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoRed)
        EchoCheckItem("Bascule respiratoire du septum interventriculaire ('Rebond Septal')", cpSeptalBounce) { cpSeptalBounce = it }
        EchoCheckItem("Vitesse e' médiale (septale) ≥ 9 cm/s", cpMedialEPrimeGe9) { cpMedialEPrimeGe9 = it }
        EchoCheckItem("Annulus Reversus : e' médial > e' latéral", cpAnnulusReversus) { cpAnnulusReversus = it }
        EchoCheckItem("Variation respiratoire onde E mitrale > 25% et tricuspide > 40%", cpMitralVarGt25) { cpMitralVarGt25 = it }
        EchoCheckItem("Veines Sus-Hépatiques : Inversion télédiastolique expiratoire ≥ 0,79", cpHepaticExpRevGe079) { cpHepaticExpRevGe079 = it }

        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Signes de Cardiomyopathie Restrictive (CMR) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoBlue)
        EchoCheckItem("Vitesse e' médiale effondrée < 7 cm/s (< 5 cm/s dans l'Amylose)", rcmMedialEPrimeLt7) { rcmMedialEPrimeLt7 = it }
        EchoCheckItem("Rapport E/e' très élevé > 15", rcmEePrimeGt15) { rcmEePrimeGt15 = it }
        EchoCheckItem("Dilatation Biatriale Majeure (LAVI > 48 mL/m²) avec profil E/A > 2,0", rcmBiatrialEnlargement) { rcmBiatrialEnlargement = it }
        EchoCheckItem("Strain GLS : Préservation Apicale ('Cherry-on-Top')", rcmApicalSparing) { rcmApicalSparing = it }

        DiagnosticVerdictBox(verdict = verdictText, isAlert = isAlert)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiastolicFunctionToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var abnEPrime by remember { mutableStateOf(true) }
    var abnEePrime by remember { mutableStateOf(true) }
    var abnLavi by remember { mutableStateOf(true) }
    var abnTrVmax by remember { mutableStateOf(false) }
    var eaRatioText by remember { mutableStateOf("1.4") }
    var peakECmSText by remember { mutableStateOf("85") }

    val ea = eaRatioText.toFloatOrNull() ?: 1.4f
    val peakE = peakECmSText.toFloatOrNull() ?: 85f
    val positiveCount = listOf(abnEPrime, abnEePrime, abnLavi, abnTrVmax).count { it }
    val fillingCritCount = listOf(abnEePrime, abnLavi, abnTrVmax).count { it }

    val (diastolicVerdict, badgeText, isAlert) = when {
        positiveCount <= 1 && ea in 0.8f..1.99f -> Triple(
            "Fonction Diastolique NORMALE ($positiveCount/4 critères anormaux) → Pression dans l'Oreillette Gauche (POG) normale.",
            "Normale ($positiveCount/4)",
            false
        )
        ea <= 0.8f && peakE <= 50f -> Triple(
            "DYSFONCTION DIASTOLIQUE GRADE I (Trouble de la relaxation : E/A ≤ 0,8 + Onde E ≤ 50 cm/s) → Pression de remplissage (POG) NORMALE.",
            "Grade I • POG Normale",
            false
        )
        ea >= 2.0f -> Triple(
            "DYSFONCTION DIASTOLIQUE GRADE III — PROFIL RESTRICTIF (E/A ≥ 2,0, TD < 160 ms) → Pressions de remplissage VG TRÈS ÉLEVÉES !",
            "Grade III • Restrictif !",
            true
        )
        fillingCritCount >= 2 -> Triple(
            "DYSFONCTION DIASTOLIQUE GRADE II — PROFIL PSEUDONORMAL ($fillingCritCount/3 critères de pression positifs : E/e'>14, LAVI>34, Vmax IT>2,8) → Pressions de remplissage VG ÉLEVÉES.",
            "Grade II • POG Élevée",
            true
        )
        else -> Triple(
            "FONCTION DIASTOLIQUE INDÉTERMINÉE → Compléter par le ratio S/D du flux veineux pulmonaire (< 1 = POG élevée) ou la durée Ar-A.",
            "Indéterminée",
            false
        )
    }

    ToggleableClinicalListCard(
        badge = "DIASTOLE • ASE/EACVI",
        title = "Fonction Diastolique VG & Pressions de Remplissage (Algorithme 2 Étapes)",
        subtitle = "Calculateur interactif en 4 variables (e', E/e', LAVI, Vmax IT) + Gradation automatique Grades I, II, III",
        liveMetricBadge = badgeText,
        isMetricAlert = isAlert,
        accentColor = EchoBlue,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ASE / EACVI de Gradation de la Fonction Diastolique VG",
            guidelineSource = "Nagueh et al. ASE / EACVI Diastolic Function Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Étape A (FEVG Préservée) : Tester les 4 Variables Diastoliques Clés", "(1) e' septal < 7 ou latéral < 10 cm/s • (2) E/e' moyen > 14 • (3) LAVI > 34 mL/m² • (4) Vmax IT > 2,8 m/s. Si ≥ 3/4 positifs → Dysfonction Diastolique.", "≥ 3/4 Critères", false),
                EchoDecisionStep("2", "Étape B : Analyser le Flux Transmitral (Ratio E/A & Vitesse Onde E)", "• E/A ≤ 0,8 + E ≤ 50 cm/s → Grade I (POG Normale).\n• E/A ≥ 2,0 → Grade III Restrictif (POG Très Élevée).", "E/A ≤ 0,8 vs ≥ 2,0", true),
                EchoDecisionStep("3", "Étape C : Si E/A ≤ 0,8 avec E > 50 cm/s OU 0,8 < E/A < 2,0", "Évaluer les 3 critères de pression (E/e' > 14, LAVI > 34 mL/m², Vmax IT > 2,8 m/s) : Si ≥ 2/3 positifs → Grade II (POG Élevée) ; si ≤ 1/3 négatifs → Grade I (POG Normale).", "≥ 2/3 → Grade II", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Ratio E/A Mitral", eaRatioText, { eaRatioText = it }, Modifier.weight(1f))
            EchoNumericInput("Vitesse Onde E (cm/s)", peakECmSText, { peakECmSText = it }, Modifier.weight(1f))
        }
        Text("Variables Anormales ASE / EACVI :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        EchoCheckItem("1. e' septal < 7 cm/s OU e' latéral < 10 cm/s", abnEPrime) { abnEPrime = it }
        EchoCheckItem("2. Rapport E/e' Moyen > 14 (ou septal > 15, ou latéral > 13)", abnEePrime) { abnEePrime = it }
        EchoCheckItem("3. Volume OG Indexé (LAVI) > 34 mL/m²", abnLavi) { abnLavi = it }
        EchoCheckItem("4. Vitesse Maximale IT > 2,8 m/s", abnTrVmax) { abnTrVmax = it }
        DiagnosticVerdictBox(verdict = diastolicVerdict, isAlert = isAlert)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HcmToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var maxWallMmText by remember { mutableStateOf("21") }
    var laDiamMmText by remember { mutableStateOf("45") }
    var lvotVmaxMsText by remember { mutableStateOf("3.8") }
    var hcmAgeText by remember { mutableStateOf("46") }
    var familyHxScd by remember { mutableStateOf(false) }
    var nsvtOnHolter by remember { mutableStateOf(true) }
    var unexplainedSyncope by remember { mutableStateOf(false) }
    var apicalAneurysmOrLowEf by remember { mutableStateOf(false) }

    val wallMm = (maxWallMmText.toFloatOrNull() ?: 21f).coerceIn(10f, 35f)
    val laMm = (laDiamMmText.toFloatOrNull() ?: 45f).coerceIn(25f, 70f)
    val lvotVmax = (lvotVmaxMsText.toFloatOrNull() ?: 3.8f).coerceAtLeast(0.5f)
    val lvotGrad = 4f * lvotVmax * lvotVmax
    val age = (hcmAgeText.toFloatOrNull() ?: 46f).coerceIn(16f, 85f)

    // ESC HCM Risk-SCD prognostic index
    val pi = (0.15939858 * wallMm) -
        (0.00294271 * wallMm * wallMm) +
        (0.0259082 * laMm) +
        (0.00446131 * lvotGrad.coerceAtMost(154f)) +
        (if (familyHxScd) 0.4583082 else 0.0) +
        (if (nsvtOnHolter) 0.82639195 else 0.0) +
        (if (unexplainedSyncope) 0.71650361 else 0.0) -
        (0.01799934 * age)
    val scd5YrPct = ((1.0 - Math.pow(0.998, Math.exp(pi))) * 100.0).toFloat().coerceIn(0.5f, 45f)

    val isHighRisk = scd5YrPct >= 6.0f || apicalAneurysmOrLowEf || wallMm >= 30f

    ToggleableClinicalListCard(
        badge = "CM #1 • CMH & HCM-SCD",
        title = "Cardiomyopathie Hypertrophique (CMH) : Score ESC HCM Risk-SCD & SAM",
        subtitle = "Calculateur du risque de mort subite à 5 ans (Indication DAI) + Gradient dynamique CCVG (4V²) & Mavacamten",
        liveMetricBadge = "SCD 5a ${"%.1f".format(scd5YrPct)}% • Grad ${"%.0f".format(lvotGrad)} mmHg",
        isMetricAlert = isHighRisk || lvotGrad >= 50f,
        accentColor = EchoRed,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ESC 2023 de la CMH : Obstruction CCVG & Prévention Mort Subite",
            guidelineSource = "ESC Cardiomyopathies Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Critère Diagnostique d'Épaisseur Pariétale VG", "Épaisseur télédiastolique ≥ 15 mm dans ≥ 1 segment (ou ≥ 13 mm chez apparenté 1er degré / génétique +).", "Épaisseur ≥ 15 mm", false),
                EchoDecisionStep("2", "Recherche d'Obstruction Dynamique de la CCVG (Repos + Valsalva / Effort)", "Gradient pic ≥ 30 mmHg = Forme Obstructive (CMHO). Si Gradient ≥ 50 mmHg + NYHA II–IV malgré bêta-bloquant/vérapamil → Mavacamten ou Réduction Septale (Myectomie / Alcoolisation).", "Grad ≥ 50 mmHg", true),
                EchoDecisionStep("3", "Stratification du Risque de Mort Subite à 5 ans (Score ESC HCM Risk-SCD)", "• Risque ≥ 6% à 5 ans → DAI recommandé (Classe IIa).\n• Risque 4–5,9% (ou FEVG < 50%, Anévrisme apical, LGE IRM ≥ 15%) → Discuter DAI (Classe IIb).\n• Risque < 4% → Pas d'indication de DAI en prévention primaire.", "SCD ≥ 6% → DAI", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur ESC HCM Risk-SCD & Gradient Dynamique CCVG :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 4, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Épaisseur Max (mm)", maxWallMmText, { maxWallMmText = it }, Modifier.weight(1f))
            EchoNumericInput("Diamètre OG (mm)", laDiamMmText, { laDiamMmText = it }, Modifier.weight(1f))
            EchoNumericInput("Vmax CCVG (m/s)", lvotVmaxMsText, { lvotVmaxMsText = it }, Modifier.weight(1f))
            EchoNumericInput("Âge (ans)", hcmAgeText, { hcmAgeText = it }, Modifier.weight(1f))
        }
        EchoCheckItem("ATCD familial de mort subite chez ≥ 1 apparenté au 1er degré < 40 ans", familyHxScd) { familyHxScd = it }
        EchoCheckItem("TV non soutenue (TVNS ≥ 3 complexes ≥ 120 bpm) au Holter ECG", nsvtOnHolter) { nsvtOnHolter = it }
        EchoCheckItem("Syncope inexpliquée dans les 6 derniers mois", unexplainedSyncope) { unexplainedSyncope = it }
        EchoCheckItem("Marqueur majeur additionnel : Anévrisme Apical VG, FEVG < 50% ou Rehaussement Tardif IRM ≥ 15%", apicalAneurysmOrLowEf) { apicalAneurysmOrLowEf = it }
        DiagnosticVerdictBox(
            verdict = "Gradient Max CCVG = ${"%.0f".format(lvotGrad)} mmHg (${if (lvotGrad >= 50f) "Seuil ≥ 50 mmHg atteint → Indication Mavacamten / Réduction septale si symptomatique" else if (lvotGrad >= 30f) "CMH Obstructive ≥ 30 mmHg" else "Non obstructive < 30 mmHg"})\n" +
                "Risque ESC HCM-SCD à 5 ans = ${"%.1f".format(scd5YrPct)}% → " + when {
                    scd5YrPct >= 6.0f || apicalAneurysmOrLowEf -> "HAUT RISQUE — Implantation d'un Défibrillateur (DAI) recommandée (ESC Classe IIa)."
                    scd5YrPct >= 4.0f -> "RISQUE INTERMÉDIAIRE (4–6%) — DAI à discuter."
                    else -> "FAIBLE RISQUE (< 4%) — DAI non indiqué."
                },
            isAlert = isHighRisk || lvotGrad >= 50f
        )
    }
}

@Composable
private fun AmyloidosisToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    // Multiparametric Echo IWT Score (Increased Wall Thickness Score for Cardiac Amyloidosis, 0-10 pts)
    var iwtRelWallThickness by remember { mutableStateOf(true) }    // RWT > 0.6 (+3 pts)
    var iwtEePrimeGt11 by remember { mutableStateOf(true) }         // E/e' > 11 (+1 pt)
    var iwtTapseLe19 by remember { mutableStateOf(true) }           // TAPSE <= 19 mm (+2 pts)
    var iwtGlsGeMinus13 by remember { mutableStateOf(true) }        // GLS >= -13% (+1 pt)
    var iwtApexToBaseRatio by remember { mutableStateOf(true) }     // Systolic longitudinal apex-to-base ratio > 2.9 (+3 pts)

    val iwtScore = (if (iwtRelWallThickness) 3 else 0) +
        (if (iwtEePrimeGt11) 1 else 0) +
        (if (iwtTapseLe19) 2 else 0) +
        (if (iwtGlsGeMinus13) 1 else 0) +
        (if (iwtApexToBaseRatio) 3 else 0)

    ToggleableClinicalListCard(
        badge = "CM #2 • AMYLOSE IWT",
        title = "Amylose Cardiaque (ATTR / AL) : Score Écho IWT & Algorithme Non Invasif",
        subtitle = "Score IWT (0–10 pts), Signe 5-5-5, Préservation Apicale GLS & Algorithme Scintigraphie + Immunofixation",
        liveMetricBadge = "Score IWT $iwtScore/10",
        isMetricAlert = iwtScore >= 8,
        accentColor = EchoAmber,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme Non Invasif ESC du Diagnostic d'Amylose Cardiaque",
            guidelineSource = "ESC Position Statement on Cardiac Amyloidosis (Garcia-Pavia / Gillmore)",
            steps = listOf(
                EchoDecisionStep("1", "Suspicion Échocardiographique (Paroi VG ≥ 12 mm + Red Flags)", "Score IWT ≥ 8/10, Signe 5-5-5 (s', e', a' < 5 cm/s), Préservation Apicale GLS ('Cherry-on-Top'), Discordance ECG microvolté / HVG écho.", "IWT ≥ 8 • GLS Apex", true),
                EchoDecisionStep("2", "Bilan Biologique Hématologique + Scintigraphie Osseuse (En Parallèle !)", "Prescrire simultanément : (A) Immunofixation sang & urines + Dosage des Chaînes Légères Libres sériques Kappa/Lambda ET (B) Scintigraphie osseuse au 99mTc-PYP / DPD / HMDP.", "IFE + CLL + Scinti", true),
                EchoDecisionStep("3", "Fixation Cardiaque Perugini Grade 2 ou 3 SANS Gammapathie Monoclonale", "Diagnostic d'Amylose ATTR CONFIRMÉ de façon 100% non invasive (VPP ~100%) → Séquençage gène TTR (ATTRv vs ATTRwt) et traitement par Tafamidis.", "Grade 2–3 + IFE(-) = ATTR", false),
                EchoDecisionStep("4", "Gammapathie Monoclonale Positive (IFE+ ou Ratio CLL anormal)", "URGENCE HÉMATOLOGIQUE (Suspicion d'Amylose AL) → Biopsie histologique (glandes salivaires / graisse / endomyocardique) avec typage en spectrométrie de masse.", "IFE(+) → Urgence AL !", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur du Score Échographique IWT (Increased Wall Thickness, Boldrini et al. — 0 à 10 pts) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        EchoCheckItem("Épaisseur Pariétale Relative (RWT = 2 × PPVG / DTDVG) > 0,6 (+3 pts)", iwtRelWallThickness) { iwtRelWallThickness = it }
        EchoCheckItem("Rapport E/e' > 11 (+1 pt)", iwtEePrimeGt11) { iwtEePrimeGt11 = it }
        EchoCheckItem("TAPSE ≤ 19 mm (+2 pts)", iwtTapseLe19) { iwtTapseLe19 = it }
        EchoCheckItem("Strain Longitudinal Global (GLS) altéré ≥ -13% (valeur absolue ≤ 13%) (+1 pt)", iwtGlsGeMinus13) { iwtGlsGeMinus13 = it }
        EchoCheckItem("Préservation Apicale : Ratio Strain Apical / Basal > 2,9 ('Cherry-on-Top') (+3 pts)", iwtApexToBaseRatio) { iwtApexToBaseRatio = it }
        DiagnosticVerdictBox(
            verdict = "Score Écho IWT : $iwtScore / 10 pts → " + when {
                iwtScore >= 8 -> "AMYLOSE CARDIAQUE TRÈS PROBABLE (Score ≥ 8 : Spécificité > 90%) → Réaliser immédiatement Immunofixation + Chaînes légères libres + Scintigraphie osseuse DPD/PYP."
                iwtScore in 5..7 -> "PROBABILITÉ INTERMÉDIAIRE (Score 5–7) → Compléter par IRM cardiaque (T1 mapping / ECV) et bilan biologique/scintigraphique."
                else -> "FAIBLE PROBABILITÉ d'Amylose Cardiaque (Score < 5)."
            },
            isAlert = iwtScore >= 8
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DcmArvcLvncToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var rvotPlaxMmText by remember { mutableStateOf("34") }
    var rvotPsaxMmText by remember { mutableStateOf("37") }
    var rvFacPctText by remember { mutableStateOf("31") }
    var rvAkinesiaOrAneurysm by remember { mutableStateOf(true) }
    var ncMmText by remember { mutableStateOf("14") }
    var cMmText by remember { mutableStateOf("6") }

    val plax = rvotPlaxMmText.toFloatOrNull() ?: 34f
    val psax = rvotPsaxMmText.toFloatOrNull() ?: 37f
    val fac = rvFacPctText.toFloatOrNull() ?: 31f
    val ncRatio = (ncMmText.toFloatOrNull() ?: 14f) / (cMmText.toFloatOrNull() ?: 6f).coerceAtLeast(1f)

    val arvcStatus = when {
        rvAkinesiaOrAneurysm && (plax >= 32f || psax >= 36f || fac <= 33f) ->
            "CRITÈRE ÉCHO MAJEUR TASK FORCE 2010 DE DVDA / ARVC POSITIF (Akinésie/dyskinésie régionale du VD + CCVD PLAX ≥ 32 mm, PSAX ≥ 36 mm ou FAC ≤ 33%)."
        rvAkinesiaOrAneurysm && (plax in 29f..31.9f || psax in 32f..35.9f || fac in 33.1f..40f) ->
            "CRITÈRE ÉCHO MINEUR TASK FORCE 2010 DE DVDA / ARVC POSITIF."
        else -> "Critères échographiques Task Force 2010 de DVDA non réunis."
    }

    ToggleableClinicalListCard(
        badge = "CM #3 • CMD/DVDA/NCLV",
        title = "CMD, DVDA / ARVC (Task Force), Takotsubo & Non-Compaction (Jenni)",
        subtitle = "Calculateur Task Force 2010 DVDA (CCVD PLAX/PSAX, FAC) + Ratio Jenni NC/C > 2,0 & Algorithme Takotsubo",
        liveMetricBadge = "NC/C ${"%.1f".format(ncRatio)} • FAC ${fac.toInt()}%",
        isMetricAlert = (rvAkinesiaOrAneurysm && (plax >= 32f || fac <= 33f)) || ncRatio > 2.0f,
        accentColor = EchoTeal,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ESC des Cardiomyopathies Dilatées, DVDA, Takotsubo & NCLV",
            guidelineSource = "ESC 2023 Cardiomyopathy Guidelines & Marcus Task Force 2010",
            steps = listOf(
                EchoDecisionStep("1", "Cardiomyopathie Dilatée (CMD) — Seuils Volumétriques & Sphéricité", "FEVG < 40% (HFrEF) + DTDVG > 58 mm (H) / > 52 mm (F) ou VTDVGi > 74 mL/m² (H) / > 61 mL/m² (F) + Indice de Sphéricité < 1,5 + IM fonctionnelle Type IIIb.", "FEVG < 40%", true),
                EchoDecisionStep("2", "DVDA / ARVC — Critères Majeurs Task Force 2010", "Akinésie/dyskinésie/anévrisme régional du VD + (CCVD PLAX ≥ 32 mm [≥ 19 mm/m²] OU PSAX ≥ 36 mm [≥ 21 mm/m²] OU FAC VD ≤ 33%).", "PLAX ≥ 32 • FAC ≤ 33%", true),
                EchoDecisionStep("3", "Takotsubo — Ballonisation Apicale & Obstruction CCVG", "Akinésie circonférentielle apicale dépassant un territoire coronaire + Hyperkinésie basale (Rechercher un SAM / obstruction CCVG dynamique dans 20% des cas → contre-indique les inotropes !).", "Exclure SAM CCVG", true),
                EchoDecisionStep("4", "Non-Compaction du VG (Critères de Jenni en Télésystole)", "Double couche myocardique en coupe petit axe en télésystole avec Ratio Non-Compacté / Compacté (NC/C) > 2,0 + flux Doppler couleur dans les récessus profonds.", "Ratio NC/C > 2,0", false)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur Task Force 2010 (DVDA) & Ratio de Jenni (NCLV) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("CCVD PLAX (mm)", rvotPlaxMmText, { rvotPlaxMmText = it }, Modifier.weight(1f))
            EchoNumericInput("CCVD PSAX (mm)", rvotPsaxMmText, { rvotPsaxMmText = it }, Modifier.weight(1f))
            EchoNumericInput("FAC VD (%)", rvFacPctText, { rvFacPctText = it }, Modifier.weight(1f))
            EchoNumericInput("Couche NC (mm)", ncMmText, { ncMmText = it }, Modifier.weight(1f))
            EchoNumericInput("Couche C (mm)", cMmText, { cMmText = it }, Modifier.weight(1f))
        }
        EchoCheckItem("Akinésie, dyskinésie ou anévrisme régional de la paroi du VD", rvAkinesiaOrAneurysm) { rvAkinesiaOrAneurysm = it }
        DiagnosticVerdictBox(
            verdict = "$arvcStatus\nRatio de Jenni (NC/C) = ${"%.2f".format(ncRatio)} (${if (ncRatio > 2.0f) "POSITIF > 2,0 en faveur d'une Non-Compaction du VG" else "Normal ≤ 2,0"}).",
            isAlert = (rvAkinesiaOrAneurysm && (plax >= 32f || fac <= 33f)) || ncRatio > 2.0f
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PulmonaryHypertensionToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var trvText by remember { mutableStateOf("3.1") }
    var tapseText by remember { mutableStateOf("16") }
    var paspText by remember { mutableStateOf("52") }
    var catAVentricular by remember { mutableStateOf(true) }
    var catBPulmonaryArtery by remember { mutableStateOf(true) }
    var catCIvcRa by remember { mutableStateOf(false) }

    val trv = trvText.toFloatOrNull() ?: 2.5f
    val tapse = tapseText.toFloatOrNull() ?: 20f
    val pasp = (paspText.toFloatOrNull() ?: 35f).coerceAtLeast(10f)
    val tapsePaspRatio = tapse / pasp
    val chemlaMeanPap = (0.61f * pasp) + 2f
    val catCount = listOf(catAVentricular, catBPulmonaryArtery, catCIvcRa).count { it }

    val (phProbVerdict, phShortBadge, phAlert) = when {
        trv > 3.4f || (trv in 2.9f..3.4f && catCount >= 2) ->
            Triple(
                "FORTE Probabilité Écho d'HTAP (Vmax IT ${"%.2f".format(trv)} m/s, $catCount/3 catégories positives ; PAPm Chemla ≈ ${"%.0f".format(chemlaMeanPap)} mmHg ; Couplage TAPSE/PAPs = ${"%.2f".format(tapsePaspRatio)} mm/mmHg" +
                    (if (tapsePaspRatio < 0.31f) " — DÉCOUPLAGE VD-AP SÉVÈRE < 0,31 !" else "") +
                    ") → Cathétérisme Cardiaque Droit indiqué (Classe I).",
                "Forte Prob • TAPSE/PAPs ${"%.2f".format(tapsePaspRatio)}",
                true
            )
        (trv in 2.9f..3.4f && catCount < 2) || (trv <= 2.8f && catCount >= 2) ->
            Triple(
                "Probabilité INTERMÉDIAIRE d'HTAP (Vmax IT ${"%.2f".format(trv)} m/s, $catCount/3 catégories ; PAPm Chemla ≈ ${"%.0f".format(chemlaMeanPap)} mmHg ; TAPSE/PAPs = ${"%.2f".format(tapsePaspRatio)}).",
                "Prob Intermédiaire",
                true
            )
        else ->
            Triple(
                "FAIBLE Probabilité d'HTAP (Vmax IT ≤ 2,8 m/s et < 2 catégories ; TAPSE/PAPs = ${"%.2f".format(tapsePaspRatio)}).",
                "Faible Probabilité",
                false
            )
    }

    ToggleableClinicalListCard(
        badge = "HTAP • ESC/ERS 2022",
        title = "Probabilité d'HTAP (ESC/ERS), Couplage TAPSE/PAPs & Formule de Chemla",
        subtitle = "Calculateur de probabilité d'HTAP + Indice de couplage VD-AP (TAPSE/PAPs < 0,31) & PAP moyenne de Chemla",
        liveMetricBadge = phShortBadge,
        isMetricAlert = phAlert,
        accentColor = EchoBlue,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ESC / ERS 2022 de Probabilité Échocardiographique d'HTP",
            guidelineSource = "ESC / ERS Pulmonary Hypertension Guidelines 2022",
            steps = listOf(
                EchoDecisionStep("1", "Mesurer la Vitesse Maximale du Jet d'IT (Vmax IT en Doppler Continu)", "• ≤ 2,8 m/s (ou non mesurable)\n• 2,9 à 3,4 m/s\n• > 3,4 m/s (Forte probabilité d'emblée).", "Seuils 2,8 & 3,4 m/s", true),
                EchoDecisionStep("2", "Rechercher les Signes Écho dans les 3 Catégories (A : Ventricules, B : AP, C : VCI/OD)", "Présence de signes dans ≥ 2 catégories différentes rehausse le niveau de probabilité d'un palier.", "≥ 2/3 Catégories", false),
                EchoDecisionStep("3", "Évaluer le Couplage Ventriculo-Artériel Droit (Ratio TAPSE / PAPs)", "TAPSE / PAPs < 0,55 mm/mmHg = signe d'HTP ; TAPSE / PAPs < 0,31 mm/mmHg = Découplage VD-AP sévère et marqueur pronostique péjoratif majeur.", "TAPSE/PAPs < 0,31", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Vmax IT (m/s)", trvText, { trvText = it }, Modifier.weight(1f))
            EchoNumericInput("TAPSE (mm)", tapseText, { tapseText = it }, Modifier.weight(1f))
            EchoNumericInput("PAPs (mmHg)", paspText, { paspText = it }, Modifier.weight(1f))
        }
        EchoCheckItem("Catégorie A (Ventricules) : Ratio VD/VG basal > 1,0 OU Indice d'Excentricité > 1,1 OU TAPSE/PAPs < 0,55", catAVentricular) { catAVentricular = it }
        EchoCheckItem("Catégorie B (Artère Pulmonaire) : PAT < 105 ms / Encoche méso-systolique OU Vitesse proto-diastolique IP > 2,2 m/s OU Tronc AP > 25 mm", catBPulmonaryArtery) { catBPulmonaryArtery = it }
        EchoCheckItem("Catégorie C (VCI & OD) : VCI > 21 mm avec collapsus < 50% OU Surface OD télésystolique > 18 cm²", catCIvcRa) { catCIvcRa = it }
        DiagnosticVerdictBox(verdict = phProbVerdict, isAlert = phAlert)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AortaAndDissectionToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var aoDiamMmText by remember { mutableStateOf("51") }
    var bsaM2Text by remember { mutableStateOf("1.85") }
    var heightMetersText by remember { mutableStateOf("1.74") }
    var hasBicuspidWithRisk by remember { mutableStateOf(true) }
    var hasMarfanOrLoeysDietz by remember { mutableStateOf(false) }

    val aoMm = aoDiamMmText.toFloatOrNull() ?: 51f
    val aoCm = aoMm / 10f
    val bsa = (bsaM2Text.toFloatOrNull() ?: 1.85f).coerceAtLeast(1.0f)
    val heightM = (heightMetersText.toFloatOrNull() ?: 1.74f).coerceAtLeast(1.2f)
    val asiCmM2 = aoCm / bsa
    // Svensson Aortic Cross-Sectional Area to Height Ratio (cm²/m) -> > 10 cm²/m is surgical threshold
    val svenssonRatio = (PI.toFloat() * (aoCm / 2f) * (aoCm / 2f)) / heightM

    val surgThresholdMm = when {
        hasMarfanOrLoeysDietz -> 45f
        hasBicuspidWithRisk -> 50f
        else -> 55f
    }
    val needsSurgery = aoMm >= surgThresholdMm || svenssonRatio >= 10f || asiCmM2 >= 2.75f

    ToggleableClinicalListCard(
        badge = "AORTE • DISSECTION",
        title = "Aorte Thoracique, Bicuspidie & Dissection : Indice de Svensson & Algorithme",
        subtitle = "Calculateur Index Aortique (ASI cm/m²), Ratio de Svensson (cm²/m > 10) & Algorithme Stanford A vs B",
        liveMetricBadge = "${aoMm.toInt()} mm • Svensson ${"%.1f".format(svenssonRatio)}",
        isMetricAlert = needsSurgery,
        accentColor = EchoRed,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ESC / ACC des Anévrismes Aortiques & Dissection Aiguë",
            guidelineSource = "ESC Aortic Diseases Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Suspicion de Syndrome Aortique Aigu (Score ADD-RS ≥ 1 + D-Dimères / Angio-TDM)", "Flap intimal mobile séparant Vrai Chenal (expansion systolique, flux rapide) et Faux Chenal (plus large, flux lent/thrombosé). Stanford Type A (touche l'aorte ascendante) = Chirurgie cardiaque en urgence absolue !", "Type A = Urgence Chir", true),
                EchoDecisionStep("2", "Mécanismes d'IA Aiguë dans la Dissection Type A (ETT / ETO)", "(1) Dilatation de la jonction sinotubulaire, (2) Prolapsus d'une cusp par désinsertion commissurale, (3) Invagination diastolique du flap intimal.", "3 Mécanismes IA", true),
                EchoDecisionStep("3", "Seuils Chirurgicaux Programmés de l'Aorte Ascendante", "• ≥ 55 mm : Population générale (Tricuspide ou Bicuspide sans FDR)\n• ≥ 50 mm : Bicuspidie avec FDR (HTA, Coarctation, ATCD fam, progression ≥ 3 mm/an) ou Marfan sans FDR\n• ≥ 45 mm : Marfan avec FDR, mutation TGFBR1/2 (Loeys-Dietz) ou chirurgie valvulaire aortique associée\n• Ratio de Svensson (Surface Ao cm² / Taille m) > 10 cm²/m.", "55 / 50 / 45 mm", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur d'Indexation Aortique & Ratio de Svensson :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Diamètre Max Ao (mm)", aoDiamMmText, { aoDiamMmText = it }, Modifier.weight(1f))
            EchoNumericInput("Surface Corp (m²)", bsaM2Text, { bsaM2Text = it }, Modifier.weight(1f))
            EchoNumericInput("Taille (m)", heightMetersText, { heightMetersText = it }, Modifier.weight(1f))
        }
        EchoCheckItem("Bicuspidie aortique avec facteurs de risque (ou Syndrome de Marfan sans FDR) → Seuil 50 mm", hasBicuspidWithRisk) { hasBicuspidWithRisk = it }
        EchoCheckItem("Marfan avec FDR, Loeys-Dietz (TGFBR1/2) ou remplacement valvulaire associé → Seuil 45 mm", hasMarfanOrLoeysDietz) { hasMarfanOrLoeysDietz = it }
        DiagnosticVerdictBox(
            verdict = "Diamètre = ${"%.0f".format(aoMm)} mm (Seuil applicable : ${surgThresholdMm.toInt()} mm) • Index ASI = ${"%.2f".format(asiCmM2)} cm/m² • Ratio de Svensson = ${"%.1f".format(svenssonRatio)} cm²/m\n" +
                if (needsSurgery) "SEUIL CHIRURGICAL ATTEINT (Diamètre ≥ ${surgThresholdMm.toInt()} mm ou Svensson ≥ 10 cm²/m ou ASI ≥ 2,75 cm/m²) → Indication de remplacement de l'aorte ascendante (Bentall / Tirone David)."
                else "En dessous du seuil chirurgical électif → Contrôle strict de la PA (Bêta-bloquant / ARA2) et surveillance ETT/Angio-TDM.",
            isAlert = needsSurgery
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MassesAndShuntsToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var lvotDiamCmText by remember { mutableStateOf("2.0") }
    var lvotVtiCmText by remember { mutableStateOf("20") }
    var rvotDiamCmText by remember { mutableStateOf("2.4") }
    var rvotVtiCmText by remember { mutableStateOf("24") }
    var vegSizeMmText by remember { mutableStateOf("11") }

    val lvotD = (lvotDiamCmText.toFloatOrNull() ?: 2.0f).coerceAtLeast(0.5f)
    val lvotVti = (lvotVtiCmText.toFloatOrNull() ?: 20f).coerceAtLeast(1f)
    val rvotD = (rvotDiamCmText.toFloatOrNull() ?: 2.4f).coerceAtLeast(0.5f)
    val rvotVti = (rvotVtiCmText.toFloatOrNull() ?: 24f).coerceAtLeast(1f)
    val vegMm = vegSizeMmText.toFloatOrNull() ?: 11f

    val qsSv = 0.785f * lvotD * lvotD * lvotVti
    val qpSv = 0.785f * rvotD * rvotD * rvotVti
    val qpQs = qpSv / qsSv.coerceAtLeast(1f)

    ToggleableClinicalListCard(
        badge = "MASSES • EI • Qp/Qs",
        title = "Masses Intracardiaques, Endocardite & Calculateur de Shunt (Qp/Qs)",
        subtitle = "Calculateur Qp/Qs + Seuils chirurgicaux de végétation d'endocardite (ESC 2023 : ≥ 10 mm) & Épreuve aux bulles",
        liveMetricBadge = "Qp/Qs ${"%.2f".format(qpQs)}:1 • Vég ${vegMm.toInt()} mm",
        isMetricAlert = qpQs >= 1.5f || vegMm >= 10f,
        accentColor = EchoPurple,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme ESC 2023 : Endocardite Infectieuse, Masses & Shunts (Qp/Qs)",
            guidelineSource = "ESC Endocarditis 2023 & Adult Congenital Heart Disease Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Végétation d'Endocardite Infectieuse — Indications Chirurgicales (ESC 2023)", "• Choc cardiogénique / OAP par fuite aiguë ou obstruction = Urgence (< 24h, Classe I).\n• Infection non contrôlée (Abcès périannulaire, pseudo-anévrisme, fistule, BAV neuf) = Urgente (3–5j, Classe I).\n• Prévention embolique : Végétation ≥ 10 mm après ≥ 1 embolie (Classe I) ou ≥ 10 mm avec sténose/fuite sévère (Classe IIa) ou Très grande végétation ≥ 30 mm isolée (Classe IIa).", "Vég ≥ 10 mm / Abcès", true),
                EchoDecisionStep("2", "Diagnostic Différentiel des Masses Intracardiaques", "• Thrombus : Apex VG akinétique ou Auricule gauche (FA)\n• Myxome : Fosse ovale SIA, pédiculé, mobile\n• Fibroélastome papillaire : Face d'aval des valves (aortique/mitrale), aspect d'anémone de mer.", "Localisation & Base", false),
                EchoDecisionStep("3", "Quantification d'un Shunt par Ratio Qp / Qs & Épreuve aux Microbulles", "• Qp / Qs ≥ 1,5:1 avec dilatation des cavités droites (et RVP < 5 UW) → Indication de fermeture de CIA/CIV.\n• Test au sérum salé agité : Passage OG en ≤ 3 cycles = FOP/CIA ; > 5 cycles = Shunt intrapulmonaire.", "Qp/Qs ≥ 1,5:1", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur du Ratio Qp / Qs & Taille de Végétation :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 5, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Diam CCVG (cm)", lvotDiamCmText, { lvotDiamCmText = it }, Modifier.weight(1f))
            EchoNumericInput("ITV CCVG (cm)", lvotVtiCmText, { lvotVtiCmText = it }, Modifier.weight(1f))
            EchoNumericInput("Diam CCVD (cm)", rvotDiamCmText, { rvotDiamCmText = it }, Modifier.weight(1f))
            EchoNumericInput("ITV CCVD (cm)", rvotVtiCmText, { rvotVtiCmText = it }, Modifier.weight(1f))
            EchoNumericInput("Végétation (mm)", vegSizeMmText, { vegSizeMmText = it }, Modifier.weight(1f))
        }
        DiagnosticVerdictBox(
            verdict = "Qp = ${"%.0f".format(qpSv)} mL | Qs = ${"%.0f".format(qsSv)} mL → Ratio Qp / Qs = ${"%.2f".format(qpQs)} : 1,0 (" +
                when {
                    qpQs >= 1.5f -> "Shunt Gauche-Droite SIGNIFICATIF ≥ 1,5:1 → Indication de fermeture si surcharge volumique et RVP < 5 UW)"
                    qpQs < 0.9f -> "Shunt Droite-Gauche < 1,0 → Rechercher Eisenmenger)"
                    else -> "Shunt modeste < 1,5:1)"
                } + "\nVégétation = ${vegMm.toInt()} mm → " +
                when {
                    vegMm >= 30f -> "Végétation GEANTE ≥ 30 mm : Indication chirurgicale préventive (ESC Classe IIa)."
                    vegMm >= 10f -> "Seuil critique ≥ 10 mm atteint : Chirurgie urgente (Classe I) si épisode embolique ou dysfonction valvulaire sévère associée."
                    else -> "Végétation < 10 mm : Antibiothérapie ciblée et contrôle ETT/ETO."
                },
            isAlert = qpQs >= 1.5f || vegMm >= 10f
        )
    }
}

@Composable
private fun AcuteEmergenciesToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    // Halpern / ESC Echocardiographic Tamponade Urgency Score
    var tampEffusionGt20Mm by remember { mutableStateOf(true) }
    var tampRaSystolicCollapse by remember { mutableStateOf(true) }
    var tampRvDiastolicCollapse by remember { mutableStateOf(true) }
    var tampMitralVarGt25 by remember { mutableStateOf(true) }
    var tampIvcPlethora by remember { mutableStateOf(true) }

    val tampScore = (if (tampEffusionGt20Mm) 2 else 0) +
        (if (tampRaSystolicCollapse) 1 else 0) +
        (if (tampRvDiastolicCollapse) 2 else 0) +
        (if (tampMitralVarGt25) 2 else 0) +
        (if (tampIvcPlethora) 2 else 0)

    ToggleableClinicalListCard(
        badge = "URGENCE CARDIO",
        title = "Tamponnade (Score Écho), Embolie Pulmonaire (60/60) & Complications Post-IDM",
        subtitle = "Score Échocardiographique de Tamponnade (0–9 pts) + Algorithme EP Grave (McConnell, 60/60) & Ruptures Post-STEMI",
        liveMetricBadge = "Tamponnade $tampScore/9",
        isMetricAlert = tampScore >= 5,
        accentColor = EchoRed,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme POCUS d'Urgence devant un État de Choc en Cardiologie",
            guidelineSource = "ESC Pericardial, Acute PE & ACS Guidelines",
            steps = listOf(
                EchoDecisionStep("1", "Tamponnade Cardiaque — Péricardiocentèse Échoguidée Immédiate", "Pléthore VCI > 21 mm (< 50% collapsus : sensibilité 97%) + Collapsus télé-systolique OD (> 1/3 du cycle) + Collapsus proto-diastolique VD + Variation respiratoire onde E mitrale > 25% et tricuspide > 40%.", "Drainage Immédiat", true),
                EchoDecisionStep("2", "Embolie Pulmonaire à Haut Risque (Choc + Cœur Pulmonaire Aigu)", "Ratio VD/VG > 1,0 + Septum paradoxal en D + Signe de McConnell (akinésie paroi libre médiane VD avec apex hyperkinétique) + Signe 60/60 (PAT ≤ 60 ms ET Gradient IT ≤ 60 mmHg) → Thrombolyse systémique immédiate (Classe I).", "Signe 60/60 + McConnell", true),
                EchoDecisionStep("3", "Complications Mécaniques Post-Infarctus (J1 à J7 post-STEMI)", "• CIV post-IDM : Shunt G-D turbulent transseptal (apical dans IDM antérieur ; basal dans IDM inférieur).\n• Rupture de pilier (postéro-médial ++) : IM torrentielle aiguë avec feuillet flottant.\n• Faux anévrisme : Collet étroit (< 50% du diamètre de la cavité).", "Chirurgie / ECMO", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Score Échocardiographique de Sévérité de Tamponnade (0 à 9 pts) :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoRed)
        EchoCheckItem("Épanchement péricardique circonférentiel > 20 mm ('Swinging Heart') (+2 pts)", tampEffusionGt20Mm) { tampEffusionGt20Mm = it }
        EchoCheckItem("Collapsus télé-systolique de l'Oreillette Droite > 1/3 du cycle (+1 pt)", tampRaSystolicCollapse) { tampRaSystolicCollapse = it }
        EchoCheckItem("Collapsus proto-diastolique du Ventricule Droit (+2 pts)", tampRvDiastolicCollapse) { tampRvDiastolicCollapse = it }
        EchoCheckItem("Variation respiratoire réciproque : Onde E mitrale > 25% / Tricuspide > 40% (+2 pts)", tampMitralVarGt25) { tampMitralVarGt25 = it }
        EchoCheckItem("Pléthore de la VCI (> 21 mm avec collapsus inspiratoire < 50%) (+2 pts)", tampIvcPlethora) { tampIvcPlethora = it }
        DiagnosticVerdictBox(
            verdict = "Score Écho de Tamponnade : $tampScore / 9 pts → " + when {
                tampScore >= 5 -> "TAMPONNADE ÉCHOCARDIOGRAPHIQUE CONFIRMÉE → Indication de péricardiocentèse évacuatrice échoguidée en urgence (remplissage prudent en attente, proscrire les diurétiques et la ventilation en pression positive excessive)."
                tampScore in 3..4 -> "PRÉ-TAMPONNADE / RETENTISSEMENT HÉMODYNAMIQUE DÉBUTANT → Surveillance scopée rapprochée et préparer le drainage."
                else -> "Épanchement péricardique sans signe échographique de tamponnade."
            },
            isAlert = tampScore >= 5
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DopplerHemodynamicsToggleCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    var lvotDiamCmText by remember { mutableStateOf("2.0") }
    var lvotVtiCmText by remember { mutableStateOf("14.0") }
    var hrBpmText by remember { mutableStateOf("95") }
    var bsaM2Text by remember { mutableStateOf("1.85") }
    var mapMmHgText by remember { mutableStateOf("68") }
    var rapMmHgText by remember { mutableStateOf("15") }
    var eePrimeText by remember { mutableStateOf("18.0") }

    val d = (lvotDiamCmText.toFloatOrNull() ?: 2.0f).coerceAtLeast(0.5f)
    val vti = (lvotVtiCmText.toFloatOrNull() ?: 14f).coerceAtLeast(1f)
    val hr = (hrBpmText.toFloatOrNull() ?: 95f).coerceAtLeast(20f)
    val bsa = (bsaM2Text.toFloatOrNull() ?: 1.85f).coerceAtLeast(0.8f)
    val map = (mapMmHgText.toFloatOrNull() ?: 68f).coerceAtLeast(20f)
    val rap = (rapMmHgText.toFloatOrNull() ?: 15f).coerceAtLeast(0f)
    val eePrime = (eePrimeText.toFloatOrNull() ?: 18f).coerceAtLeast(1f)

    val lvotArea = 0.785f * d * d
    val svMl = lvotArea * vti
    val sviMlM2 = svMl / bsa
    val coLMin = (svMl * hr) / 1000f
    val ciLMinM2 = coLMin / bsa
    val svrDyn = (80f * (map - rap).coerceAtLeast(5f)) / coLMin.coerceAtLeast(0.5f)
    val estPcwp = (1.24f * eePrime) + 1.9f
    val cpoWatts = (map * coLMin) / 451f

    val (shockProfile, shortBadge, isAlert) = when {
        ciLMinM2 < 2.2f && estPcwp >= 18f ->
            Triple(
                "FROID & HUMIDE — CHOC CARDIOGÉNIQUE (IC ${"%.2f".format(ciLMinM2)} L/min/m² < 2,2, VESi ${"%.0f".format(sviMlM2)} mL/m², CPO ${"%.2f".format(cpoWatts)} W, PCP Nagueh ${"%.0f".format(estPcwp)} mmHg ≥ 18, RVS ${"%.0f".format(svrDyn)} dyn·s·cm⁻⁵) → Inotrope (Dobutamine) ± Noradrénaline + Déplétion / Assistance mécanique si CPO < 0,6 W.",
                "IC ${"%.1f".format(ciLMinM2)} • CPO ${"%.2f".format(cpoWatts)}W",
                true
            )
        ciLMinM2 < 2.2f && estPcwp < 14f && rap <= 5f ->
            Triple(
                "FROID & SEC — CHOC HYPOVOLÉMIQUE (IC ${"%.2f".format(ciLMinM2)} L/min/m², PCP basse ${"%.0f".format(estPcwp)} mmHg, POD basse) → Test de lever de jambes passif (répondeur si hausse ITV ≥ 15%) et remplissage vasculaire.",
                "IC ${"%.1f".format(ciLMinM2)} • Hypovolémie",
                true
            )
        ciLMinM2 >= 2.5f && svrDyn < 800f ->
            Triple(
                "CHAUD & VASODILATÉ — CHOC DISTRIBUTIF / VASOPLÉGIQUE (IC élevé ${"%.2f".format(ciLMinM2)} L/min/m², RVS effondrées ${"%.0f".format(svrDyn)} dyn·s·cm⁻⁵ < 800) → Noradrénaline IV en 1re intention.",
                "IC ${"%.1f".format(ciLMinM2)} • RVS Basses",
                true
            )
        else ->
            Triple(
                "PROFIL HÉMODYNAMIQUE ÉQUILIBRÉ (VES ${"%.0f".format(svMl)} mL, VESi ${"%.0f".format(sviMlM2)} mL/m², DC ${"%.2f".format(coLMin)} L/min, IC ${"%.2f".format(ciLMinM2)} L/min/m², CPO ${"%.2f".format(cpoWatts)} W, PCP ${"%.0f".format(estPcwp)} mmHg, RVS ${"%.0f".format(svrDyn)} dyn·s·cm⁻⁵).",
                "IC ${"%.1f".format(ciLMinM2)} • CPO ${"%.2f".format(cpoWatts)}W",
                false
            )
    }

    ToggleableClinicalListCard(
        badge = "SWAN-GANZ DOPPLER",
        title = "Hémodynamique Doppler Non Invasive : IC, VESi, CPO, RVS & PCP Nagueh",
        subtitle = "Calculateur Swan-Ganz Écho complet (Index Cardiaque, Cardiac Power Output CPO, RVS, PCP) & Profilage du Choc",
        liveMetricBadge = shortBadge,
        isMetricAlert = isAlert,
        accentColor = EchoTeal,
        expanded = expanded,
        onToggle = onToggle
    ) {
        EchoDecisionTreeCard(
            algorithmTitle = "Algorithme de Profilage Hémodynamique Doppler au Chevet (Forrester Écho)",
            guidelineSource = "ESC Acute Heart Failure & Cardiogenic Shock Consensus",
            steps = listOf(
                EchoDecisionStep("1", "Calculer le Volume d'Éjection (VES = π·r² × ITV_CCVG) & l'Index Cardiaque (IC)", "ITV CCVG normale : 18–22 cm. Si ITV < 15 cm ou IC < 2,2 L/min/m² (VESi < 35 mL/m²) → État d'hypoperfusion / Bas Débit.", "IC < 2,2 L/min/m²", true),
                EchoDecisionStep("2", "Estimer la Pression Capillaire Pulmonaire (Formule de Nagueh : PCP = 1,24 × E/e' + 1,9)", "• PCP ≥ 18 mmHg (E/e' > 13–15) + IC < 2,2 → Choc Cardiogénique (Froid & Humide).\n• PCP < 14 mmHg + VCI fine collapsante + IC < 2,2 → Hypovolémie (Froid & Sec).", "PCP ≥ 18 vs < 14", true),
                EchoDecisionStep("3", "Calculer la Puissance Cardiaque (Cardiac Power Output : CPO = PAM × DC / 451)", "CPO < 0,6 Watts est le prédicteur hémodynamique le plus puissant de mortalité dans le choc cardiogénique (Shock Trial) → Discuter assistance circulatoire mécanique précoce (Impella / ECMO-VA).", "CPO < 0,6 W", true)
            )
        )
        HorizontalDivider(color = CardioTheme.colors.cardBorder)
        Text("Calculateur Hémodynamique Doppler Type Swan-Ganz au Chevet :", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = EchoNavy)
        FlowRow(maxItemsInEachRow = 4, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EchoNumericInput("Diam CCVG (cm)", lvotDiamCmText, { lvotDiamCmText = it }, Modifier.weight(1f))
            EchoNumericInput("ITV CCVG (cm)", lvotVtiCmText, { lvotVtiCmText = it }, Modifier.weight(1f))
            EchoNumericInput("Fréq Card (bpm)", hrBpmText, { hrBpmText = it }, Modifier.weight(1f))
            EchoNumericInput("Surface Corp (m²)", bsaM2Text, { bsaM2Text = it }, Modifier.weight(1f))
            EchoNumericInput("PAM (mmHg)", mapMmHgText, { mapMmHgText = it }, Modifier.weight(1f))
            EchoNumericInput("POD Est. (mmHg)", rapMmHgText, { rapMmHgText = it }, Modifier.weight(1f))
            EchoNumericInput("Ratio E/e' Moyen", eePrimeText, { eePrimeText = it }, Modifier.weight(1f))
        }
        DiagnosticVerdictBox(verdict = shockProfile, isAlert = isAlert)
    }
}

// =============================================================================================
// COMPOSANTS AUXILIAIRES PARTAGÉS
// =============================================================================================

@Composable
private fun EchoNumericInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Composable
private fun WilkinsStepSelector(
    label: String,
    selectedGrade: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = EchoNavy)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..4).forEach { grade ->
                FilterChip(
                    selected = selectedGrade == grade,
                    onClick = { onSelect(grade) },
                    label = { Text("+$grade pt", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EchoCheckItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val cardioColors = CardioTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(12.dp),
        color = if (checked) cardioColors.infoContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (checked) cardioColors.info else cardioColors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = onCheckedChange)
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DiagnosticVerdictBox(
    verdict: String,
    isAlert: Boolean
) {
    val cardioColors = CardioTheme.colors
    val color = if (isAlert) cardioColors.critical else cardioColors.stable
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isAlert) cardioColors.criticalContainer else cardioColors.stableContainer,
        border = BorderStroke(1.2.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isAlert) Icons.Default.Warning else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = verdict,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )
        }
    }
}
