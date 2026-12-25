package com.cardioward.local.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.cardioward.local.ui.theme.CardioTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val FigNavy = Color(0xFF0A1E3F)
private val FigBlue = Color(0xFF1565C0)
private val FigGreen = Color(0xFF15803D)
private val FigAmber = Color(0xFFB45309)
private val FigRed = Color(0xFFB91C1C)
private val FigViolet = Color(0xFF6D28D9)
private val FigTeal = Color(0xFF0F766E)
private val FigSlate = Color(0xFF475569)

enum class FigureTone(val containerColor: Color, val borderColor: Color, val titleColor: Color) {
    NAVY(Color(0xFF0F172A), Color(0xFF1E293B), Color.White),
    INFO(Color(0xFFEFF6FF), Color(0xFF60A5FA), Color(0xFF1E3A8A)),
    OK(Color(0xFFECFDF5), Color(0xFF34D399), Color(0xFF065F46)),
    WARN(Color(0xFFFFFBEB), Color(0xFFFBBF24), Color(0xFF92400E)),
    ALERT(Color(0xFFFEF2F2), Color(0xFFF87171), Color(0xFF991B1B)),
    VIOLET(Color(0xFFF5F3FF), Color(0xFFA78BFA), Color(0xFF5B21B6))
}

private data class ResolvedFigureToneColors(
    val containerColor: Color,
    val borderColor: Color,
    val titleColor: Color,
    val bodyColor: Color
)

@Composable
private fun FigureTone.resolveAdaptiveColors(): ResolvedFigureToneColors {
    val isDark = CardioTheme.controller.isDarkTheme
    val cardio = CardioTheme.colors
    val scheme = MaterialTheme.colorScheme
    return when (this) {
        FigureTone.NAVY -> ResolvedFigureToneColors(
            containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFF0F172A),
            borderColor = if (isDark) Color(0xFF475569) else Color(0xFF1E293B),
            titleColor = Color.White,
            bodyColor = Color(0xFFE2E8F0)
        )
        FigureTone.INFO -> ResolvedFigureToneColors(
            containerColor = cardio.infoContainer,
            borderColor = cardio.info.copy(alpha = if (isDark) 0.55f else 0.45f),
            titleColor = cardio.info,
            bodyColor = scheme.onSurface
        )
        FigureTone.OK -> ResolvedFigureToneColors(
            containerColor = cardio.stableContainer,
            borderColor = cardio.stable.copy(alpha = if (isDark) 0.55f else 0.45f),
            titleColor = cardio.stable,
            bodyColor = scheme.onSurface
        )
        FigureTone.WARN -> ResolvedFigureToneColors(
            containerColor = cardio.warningContainer,
            borderColor = cardio.warning.copy(alpha = if (isDark) 0.55f else 0.45f),
            titleColor = cardio.warning,
            bodyColor = scheme.onSurface
        )
        FigureTone.ALERT -> ResolvedFigureToneColors(
            containerColor = cardio.criticalContainer,
            borderColor = cardio.critical.copy(alpha = if (isDark) 0.55f else 0.45f),
            titleColor = cardio.critical,
            bodyColor = scheme.onSurface
        )
        FigureTone.VIOLET -> ResolvedFigureToneColors(
            containerColor = if (isDark) Color(0xFF2E1065) else Color(0xFFF5F3FF),
            borderColor = if (isDark) Color(0xFFA78BFA).copy(alpha = 0.6f) else Color(0xFFA78BFA),
            titleColor = if (isDark) Color(0xFFDDD6FE) else Color(0xFF5B21B6),
            bodyColor = scheme.onSurface
        )
    }
}

@Composable
private fun adaptiveFigureAccent(color: Color): Color {
    val isDark = CardioTheme.controller.isDarkTheme
    if (!isDark) return color
    val cardio = CardioTheme.colors
    return when (color) {
        FigNavy -> MaterialTheme.colorScheme.onSurface
        FigSlate -> cardio.subtleText
        FigBlue -> cardio.info
        FigGreen -> cardio.stable
        FigAmber -> cardio.warning
        FigRed -> cardio.critical
        FigTeal -> MaterialTheme.colorScheme.secondary
        FigViolet -> Color(0xFFC4B5FD)
        else -> color
    }
}

@Composable
private fun adaptiveMatrixCellBackground(color: Color): Color {
    val isDark = CardioTheme.controller.isDarkTheme
    if (!isDark) return color
    val cardio = CardioTheme.colors
    val scheme = MaterialTheme.colorScheme
    return when (color) {
        Color.White -> scheme.surface
        Color(0xFFF8FAFC) -> scheme.surface
        Color(0xFFF1F5F9) -> scheme.surfaceVariant
        Color(0xFF0F172A) -> Color(0xFF1E293B)
        Color(0xFFDCFCE7), Color(0xFFECFDF5) -> cardio.stableContainer
        Color(0xFFFEF3C7), Color(0xFFFFFBEB) -> cardio.warningContainer
        Color(0xFFFEE2E2), Color(0xFFFFF5F5), Color(0xFFFEF2F2) -> cardio.criticalContainer
        Color(0xFFEFF6FF), Color(0xFFE0F2FE) -> cardio.infoContainer
        Color(0xFFF3E8FF), Color(0xFFF5F3FF) -> Color(0xFF2E1065)
        else -> color
    }
}

/**
 * Dispatcher central affichant des figures algorithmiques grand format basées sur les recommandations
 * officielles ASE (American Society of Echocardiography) & EACVI, ECG, CMP et protocoles Cardio.
 * Chaque figure intègre un mode plein écran zoomable vectoriel (1.0x / 1.4x / 1.8x).
 */
@Composable
fun ClinicalAlgorithmFigureForTopic(badge: String, title: String) {
    val key = "$badge $title".lowercase(Locale.FRANCE)
    when {
        // ==================== ÉCHOCARDIOGRAPHIE ASE / EACVI (16 MODULES) ====================
        key.contains("valves #1") || key.contains("sténose aortique") -> EchoAorticStenosisFigure()
        key.contains("valves #2") || key.contains("rétrécissement mitral") -> EchoMitralStenosisFigure()
        key.contains("valves #3") || key.contains("pisa ia/im") -> EchoPisaAndRegurgFigure()
        key.contains("valves #4") || key.contains("tricuspide") -> EchoTricuspidTriScoreFigure()
        key.contains("prothèse #1") || key.contains("prothèse valvulaire aortique") -> EchoAorticProsthesisFigure()
        key.contains("prothèse #2") || key.contains("prothèse mitrale") -> EchoMitralProsthesisFigure()
        key.contains("cmr vs pc") || key.contains("péricardite constrictive") -> EchoRestrictiveVsConstrictiveFigure()
        key.contains("diastole") || key.contains("fonction diastolique") -> EchoDiastologyFigure()
        key.contains("cm #1") || key.contains("hcm risk-scd") || key.contains("acc/aha 2020") -> CmpHcmScdFigure()
        key.contains("cm #2") || key.contains("amylose") -> EchoAndCmpAmyloidFigure()
        key.contains("cm #3") || key.contains("cmd/dvda") -> CmpDcmArvcLvncFigure()
        key.contains("dysplasie vd") || key.contains("task force révisés 2010") -> CmpArvcTaskForceFigure()
        key.contains("htap") || key.contains("esc/ers 2022") -> EchoPulmonaryHypertensionFigure()
        key.contains("aorte") || key.contains("dissection") -> EchoAortaDissectionFigure()
        key.contains("masses") || key.contains("duke modifiés") || key.contains("endocardite") -> EchoEndocarditisFigure()
        key.contains("urgence cardio") || key.contains("urgence usic") || key.contains("tamponnade") -> EchoTamponadeShockPocusFigure()
        key.contains("swan-ganz doppler") || key.contains("profils hémodynamiques") || key.contains("forrester") -> ForresterHemodynamicQuadrantFigure()

        // ==================== ECG (19 MODULES) ====================
        key.contains("sgarbossa") || key.contains("barcelone") -> EcgSgarbossaBarcelonaFigure()
        key.contains("brugada en 4 étapes") || key.contains("vereckei") -> EcgWideComplexVtFigure()
        key.contains("wellens") || key.contains("winter") -> EcgWellensDeWinterFigure()
        key.contains("smith à 3 variables") -> EcgSmithThreeVarFigure()
        key.contains("artère coupable") -> EcgStemiCulpritFigure()
        key.contains("blocs auriculo-ventriculaires") || key.contains("conduction") -> EcgAvBlocksFigure()
        key.contains("syndrome du qt long") || key.contains("lqts") || key.contains("schwartz") -> EcgLqtsTypesAndSchwartzFigure()
        key.contains("canalopathies") -> EcgChannelopathiesFigure()
        key.contains("dyskaliémies") || key.contains("osborn") -> EcgElectrolytesOsbornFigure()
        key.contains("hvd / rvh") || key.contains("hypertrophie ventriculaire droite") -> EcgRvhFigure()
        key.contains("tsv & flutter") || key.contains("qrs fins") -> EcgSvtAndFlutterFigure()
        key.contains("repolarisation précoce") || key.contains("spodick") -> EcgPericarditisVsErVsStemiFigure()
        key.contains("pacemaker") || key.contains("ecg #19") -> EcgPacemakerMalfunctionFigure()
        key.contains("tisdale") || key.contains("qtc") -> EcgQtcTorsadesFigure()
        key.contains("daniel") -> PulmoPeDiagnosticAndSpesiFigure()
        key.contains("hypertrophie ventriculaire gauche") -> EcgLvhStrainFigure()

        // ==================== CARDIOMYOPATHIES (8 MODULES) ====================
        key.contains("hfpef") || key.contains("hfa-peff") || key.contains("h2fpef") -> CmpHfpefAlgorithmFigure()
        key.contains("takotsubo") || key.contains("intertak") -> CmpTakotsuboVsAcsFigure()
        key.contains("myocardite") || key.contains("lake louise") -> CmpMyocarditisLakeLouiseFigure()

        // ==================== CARDIOLOGIE & ISCHÉMIE (10 MODULES) ====================
        key.contains("score heart") || key.contains("timi") -> CardioAcsRiskTimingFigure()
        key.contains("péricardite aiguë") -> CardioPericarditisFigure()
        key.contains("killip") -> ForresterHemodynamicQuadrantFigure()
        key.contains("lee (rcri)") -> CardioPerioperativeRcriFigure()

        // ==================== NÉPHROLOGIE & IRA (5 MODULES) ====================
        key.contains("kdigo") || key.contains("fena") -> NephroAkiCardiorenalFigure()
        key.contains("mehran") -> NephroContrastNephropathyFigure()
        key.contains("trou anionique") -> NephroAnionGapFigure()
        key.contains("natrémie corrigée") -> NephroDysnatremiaFigure()

        // ==================== PNEUMOLOGIE & MTEV (9 MODULES) ====================
        key.contains("wells pour embolie") || key.contains("spesi") || key.contains("règle perc") -> PulmoPeDiagnosticAndSpesiFigure()
        key.contains("tvp") -> PulmoDvtFigure()
        key.contains("curb-65") || key.contains("horowitz") || key.contains("indice rox") -> PulmoRespiratoryFailureFigure()
        key.contains("padoue") || key.contains("improve") -> PulmoVteProphylaxisFigure()
        key.contains("stop-bang") -> PulmoSaosFigure()

        // ==================== ACLS / PSE / SIGNES ====================
        key.contains("voies algorithmiques acls") -> AclsCprAlgorithmFigure()
        key.contains("auscultatoires") -> ClinicalAuscultationManeuversFigure()
        key.contains("pouls veineux jugulaire") -> ClinicalJvpWaveformFigure()
        key.contains("pouls paradoxal") -> EchoTamponadeShockPocusFigure()
        key.contains("egsys") -> ClinicalSyncopeEgsysFigure()
        key.contains("furosémide") -> PseDiureticNatriuresisFigure()
        key.contains("noradrénaline") || key.contains("dobutamine") || key.contains("lévosimendan") -> PseShockEscalationFigure()
        key.contains("fibrinolyse") -> PseFibrinolysisFigure()
        key.contains("amiodarone") || key.contains("isoprénaline") -> CardioElectricalEmergencyFigure()
    }
}

// =================================================================================================
// PRIMITIVES GRAND FORMAT & VISIONNEUSE VECTORIELLE PLEIN ÉCRAN (ZOOM 1.0x / 1.4x / 1.8x)
// =================================================================================================

@Composable
fun AlgorithmFigureFrame(
    title: String,
    source: String,
    accentColor: Color = FigBlue,
    minDiagramWidth: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    var showFullscreenAtlas by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, CardioTheme.colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header avec Source ASE/EACVI & Bouton Plein Écran
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentColor)
                    .clickable { showFullscreenAtlas = true }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AccountTree, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Column {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = source,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = { showFullscreenAtlas = true },
                    color = Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Agrandir", tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Agrandir",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (minDiagramWidth > 0.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "↔ Glisser horizontalement ou toucher « Agrandir » pour vue poster",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CardioTheme.colors.subtleText
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .horizontalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.width(minDiagramWidth),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        content = content
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    content = content
                )
            }
        }
    }

    if (showFullscreenAtlas) {
        FullscreenAlgorithmAtlasDialog(
            title = title,
            source = source,
            accentColor = accentColor,
            baseDiagramWidth = if (minDiagramWidth > 0.dp) minDiagramWidth else 420.dp,
            onDismiss = { showFullscreenAtlas = false },
            content = content
        )
    }
}

@Composable
private fun FullscreenAlgorithmAtlasDialog(
    title: String,
    source: String,
    accentColor: Color,
    baseDiagramWidth: Dp,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    var widthScale by remember { mutableFloatStateOf(1.25f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.99f)
                .fillMaxHeight(0.96f),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardioTheme.colors.headerGradientStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Atlas Vectoriel • $source",
                            color = Color(0xFF93C5FD),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(1.0f to "1×", 1.25f to "1.3×", 1.6f to "1.6×").forEach { (scale, lbl) ->
                            val active = widthScale == scale
                            Surface(
                                onClick = { widthScale = scale },
                                color = if (active) accentColor else Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = if (active) 0.85f else 0.3f))
                            ) {
                                Text(
                                    text = lbl,
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .padding(18.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier.width(baseDiagramWidth * widthScale),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowBoxNode(
    title: String,
    detail: String? = null,
    tone: FigureTone = FigureTone.INFO,
    modifier: Modifier = Modifier
) {
    val resolved = tone.resolveAdaptiveColors()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = resolved.containerColor,
        border = BorderStroke(1.3.dp, resolved.borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = resolved.titleColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
            if (!detail.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = detail,
                    color = resolved.bodyColor,
                    fontSize = 11.2.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun FlowDecisionNode(
    question: String,
    accent: Color = FigBlue,
    modifier: Modifier = Modifier
) {
    val resolvedAccent = adaptiveFigureAccent(accent)
    val fillColor = CardioTheme.colors.infoContainer
    val textColor = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            val w = size.width
            val h = size.height
            val notch = 18.dp.toPx().coerceAtMost(w * 0.12f)
            val path = Path().apply {
                moveTo(notch, 0f)
                lineTo(w - notch, 0f)
                lineTo(w, h / 2f)
                lineTo(w - notch, h)
                lineTo(notch, h)
                lineTo(0f, h / 2f)
                close()
            }
            drawPath(path = path, color = fillColor)
            drawPath(path = path, color = resolvedAccent, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
        }
        Text(
            text = question,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun FlowDownArrow(
    label: String? = null,
    color: Color = FigSlate
) {
    val resolvedColor = adaptiveFigureAccent(color)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.height(if (label != null) 28.dp else 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.width(20.dp).fillMaxHeight()) {
                val cx = size.width / 2f
                drawArrowVertical(cx, 0f, size.height - 2.dp.toPx(), resolvedColor)
            }
            if (label != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, resolvedColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = resolvedColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowCascadeDecisionRow(
    question: String,
    matchLabel: String = "OUI",
    outcomeTitle: String,
    outcomeDetail: String? = null,
    outcomeTone: FigureTone = FigureTone.ALERT,
    matchColor: Color = FigRed,
    continueLabel: String = "NON"
) {
    val resolvedMatchColor = adaptiveFigureAccent(matchColor)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1.15f)) {
                FlowDecisionNode(question = question, accent = resolvedMatchColor)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(52.dp)
            ) {
                Text(
                    text = matchLabel,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = resolvedMatchColor
                )
                Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                    val y = size.height / 2f
                    val head = 5.dp.toPx()
                    drawLine(resolvedMatchColor, Offset(0f, y), Offset(size.width - head * 0.5f, y), strokeWidth = 2.dp.toPx())
                    val tri = Path().apply {
                        moveTo(size.width, y)
                        lineTo(size.width - head, y - head * 0.7f)
                        lineTo(size.width - head, y + head * 0.7f)
                        close()
                    }
                    drawPath(tri, color = resolvedMatchColor)
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                FlowBoxNode(title = outcomeTitle, detail = outcomeDetail, tone = outcomeTone)
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1.15f), contentAlignment = Alignment.Center) {
                FlowDownArrow(label = continueLabel, color = FigSlate)
            }
            Spacer(modifier = Modifier.width(52.dp))
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun FlowTwoBranchRow(
    leftLabel: String = "OUI",
    rightLabel: String = "NON",
    leftColor: Color = FigGreen,
    rightColor: Color = FigRed,
    leftContent: @Composable ColumnScope.() -> Unit,
    rightContent: @Composable ColumnScope.() -> Unit
) {
    val lineSlate = CardioTheme.colors.subtleText
    val resolvedLeft = adaptiveFigureAccent(leftColor)
    val resolvedRight = adaptiveFigureAccent(rightColor)
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(28.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val midX = w / 2f
                val leftX = w * 0.24f
                val rightX = w * 0.76f
                val barY = h * 0.36f
                drawLine(lineSlate, Offset(midX, 0f), Offset(midX, barY), strokeWidth = 2.dp.toPx())
                drawLine(resolvedLeft, Offset(midX, barY), Offset(leftX, barY), strokeWidth = 2.dp.toPx())
                drawLine(resolvedRight, Offset(midX, barY), Offset(rightX, barY), strokeWidth = 2.dp.toPx())
                drawArrowVertical(leftX, barY, h - 1.dp.toPx(), resolvedLeft)
                drawArrowVertical(rightX, barY, h - 1.dp.toPx(), resolvedRight)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 1.dp)) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    BranchPillLabel(leftLabel, resolvedLeft)
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    BranchPillLabel(rightLabel, resolvedRight)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                content = leftContent
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                content = rightContent
            )
        }
    }
}

@Composable
private fun FlowThreeBranchRow(
    labels: List<String>,
    colors: List<Color>,
    contents: List<@Composable ColumnScope.() -> Unit>
) {
    val lineSlate = CardioTheme.colors.subtleText
    val resolvedColors = colors.map { adaptiveFigureAccent(it) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(28.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val midX = w / 2f
                val c1 = w * 0.165f
                val c2 = w * 0.50f
                val c3 = w * 0.835f
                val barY = h * 0.36f
                drawLine(lineSlate, Offset(midX, 0f), Offset(midX, barY), strokeWidth = 2.dp.toPx())
                drawLine(lineSlate, Offset(c1, barY), Offset(c3, barY), strokeWidth = 2.dp.toPx())
                drawArrowVertical(c1, barY, h - 1.dp.toPx(), resolvedColors.getOrElse(0) { lineSlate })
                drawArrowVertical(c2, barY, h - 1.dp.toPx(), resolvedColors.getOrElse(1) { lineSlate })
                drawArrowVertical(c3, barY, h - 1.dp.toPx(), resolvedColors.getOrElse(2) { lineSlate })
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 1.dp)) {
                labels.forEachIndexed { idx, lbl ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        BranchPillLabel(lbl, resolvedColors.getOrElse(idx) { lineSlate })
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            contents.forEach { block ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    content = block
                )
            }
        }
    }
}

@Composable
private fun BranchPillLabel(text: String, color: Color) {
    val resolvedColor = adaptiveFigureAccent(color)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, resolvedColor.copy(alpha = 0.7f))
    ) {
        Text(
            text = text,
            fontSize = 9.8.sp,
            fontWeight = FontWeight.ExtraBold,
            color = resolvedColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun FigureMatrixRow(
    cells: List<String>,
    bgColors: List<Color>,
    textColors: List<Color> = cells.map { FigNavy },
    isHeader: Boolean = false
) {
    val borderColor = CardioTheme.colors.cardBorder
    val defaultBg = MaterialTheme.colorScheme.surface
    val defaultText = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        cells.forEachIndexed { i, text ->
            val rawBg = bgColors.getOrElse(i) { defaultBg }
            val resolvedBg = adaptiveMatrixCellBackground(rawBg)
            val rawText = textColors.getOrElse(i) { defaultText }
            val resolvedText = if (rawText == Color.White) Color.White else adaptiveFigureAccent(rawText)
            Surface(
                modifier = Modifier.weight(if (i == 0) 1.15f else 1f),
                color = resolvedBg,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = text,
                    color = resolvedText,
                    fontSize = if (isHeader) 10.5.sp else 10.5.sp,
                    fontWeight = if (isHeader || i == 0) FontWeight.ExtraBold else FontWeight.SemiBold,
                    textAlign = if (i == 0) TextAlign.Start else TextAlign.Center,
                    lineHeight = 13.5.sp,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawArrowVertical(x: Float, yStart: Float, yEnd: Float, color: Color) {
    val head = 5.5.dp.toPx()
    drawLine(color, Offset(x, yStart), Offset(x, yEnd - head * 0.5f), strokeWidth = 2.dp.toPx())
    val tri = Path().apply {
        moveTo(x, yEnd)
        lineTo(x - head * 0.78f, yEnd - head)
        lineTo(x + head * 0.78f, yEnd - head)
        close()
    }
    drawPath(tri, color = color)
}

@Composable
private fun EcgPaperWaveformCard(
    title: String,
    subtitle: String,
    accent: Color = FigRed,
    height: Dp = 104.dp,
    modifier: Modifier = Modifier,
    drawTrace: DrawScope.(w: Float, h: Float, base: Float) -> Unit
) {
    val isDark = CardioTheme.controller.isDarkTheme
    val resolvedAccent = adaptiveFigureAccent(accent)
    val ecgPaperBg = if (isDark) Color(0xFFFDF2F4) else Color(0xFFFFF5F5)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, resolvedAccent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = resolvedAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ecgPaperBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height)
                ) {
                    val w = size.width
                    val h = size.height
                    val minorStep = 8.dp.toPx()
                    val gridColor = Color(0xFFFECDD3)
                    var gx = 0f
                    while (gx <= w) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 0.65.dp.toPx())
                        gx += minorStep
                    }
                    var gy = 0f
                    while (gy <= h) {
                        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 0.65.dp.toPx())
                        gy += minorStep
                    }
                    val base = h * 0.58f
                    drawLine(
                        color = Color(0xFF94A3B8),
                        start = Offset(0f, base),
                        end = Offset(w, base),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                    drawTrace(w, h, base)
                }
            }
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 13.5.sp
            )
        }
    }
}

private fun DrawScope.drawTracePoints(
    pts: List<Pair<Float, Float>>,
    w: Float,
    h: Float,
    color: Color = Color(0xFF0F172A)
) {
    if (pts.isEmpty()) return
    val p = Path()
    pts.forEachIndexed { idx, (xn, yn) ->
        val px = xn * w
        val py = yn * h
        if (idx == 0) p.moveTo(px, py) else p.lineTo(px, py)
    }
    drawPath(
        path = p,
        color = color,
        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

// =================================================================================================
// 1. ACLS (CODE BLEU)
// =================================================================================================

@Composable
fun AclsCprAlgorithmFigure() {
    AlgorithmFigureFrame("Arbre Décisionnel ACLS — Arrêt Cardiaque Adulte", "ERC / AHA 2021-2025", FigRed, minDiagramWidth = 460.dp) {
        FlowBoxNode(
            "Patient Inconscient, Sans Respiration Normale",
            "Alerter + MCE 30:2 (100-120/min, 5-6 cm) + O₂ 100% + Poser DSA/Scope",
            FigureTone.NAVY
        )
        FlowDownArrow("Analyse du Rythme")
        FlowTwoBranchRow(
            leftLabel = "CHOCQUABLE (FV / TVsp)",
            rightLabel = "NON CHOCQUABLE (Asystolie / AEP)",
            leftColor = FigRed,
            rightColor = FigBlue,
            leftContent = {
                FlowBoxNode("1er Choc Électrique (150-200 J)", "Puis RCP immédiate 2 min sans vérifier pouls", FigureTone.ALERT)
                FlowDownArrow("Rythme persist.")
                FlowBoxNode("Choc 2 → RCP 2 min → Choc 3", "Après 3e choc :\n• Adrénaline 1 mg / 3-5 min\n• Amiodarone 300 mg (puis 150 mg)", FigureTone.WARN)
            },
            rightContent = {
                FlowBoxNode("Adrénaline 1 mg IV/IO IMMÉDIAT", "Puis RCP continue 2 min", FigureTone.INFO)
                FlowDownArrow("Tous les 2 min")
                FlowBoxNode("Adrénaline 1 mg / 3-5 min", "Chercher & traiter d'emblée causes réversibles (4H / 4T) + Écho POCUS (< 10s)", FigureTone.WARN)
            }
        )
        FlowDownArrow("RACS / ROSC Obtenu")
        FlowBoxNode(
            "Soins Post-ACR : SpO₂ 94-98% • PAM ≥ 65 mmHg • ECG 12D (Coro si STEMI) • Contrôle Thermique ≤ 37.5°C",
            tone = FigureTone.OK
        )
    }
}

// =================================================================================================
// 2. FIGURES ÉCHOCARDIOGRAPHIE ASE & EACVI (GRAND FORMAT)
// =================================================================================================

@Composable
private fun EchoAorticStenosisFigure() {
    AlgorithmFigureFrame(
        "Algorithme ASE / EACVI 2017 — Évaluation Sténose Aortique (SVA ≤ 1.0 cm²)",
        "Baumgartner et al. JASE / EHJ 2017",
        FigBlue,
        minDiagramWidth = 520.dp
    ) {
        FlowBoxNode(
            "Surface Valvulaire Aortique (AVA) ≤ 1.0 cm² (ou AVAi ≤ 0.6 cm²/m²)",
            "Vérifier TSV/DchVG (angle, zoom PLAX), PAS brachiale & exclure contamination IM",
            FigureTone.NAVY
        )
        FlowDownArrow("Étape 1 : Vitesse Maximale & Gradient Moyen")
        FlowCascadeDecisionRow(
            question = "Vmax ≥ 4.0 m/s OU ΔP moyen ≥ 40 mmHg ?",
            matchLabel = "OUI (Haut Gradient)",
            outcomeTitle = "RAC Sévère Haut Gradient",
            outcomeDetail = "• IVS > 35 mL/m² : RAC Sévère Classique\n• IVS ≤ 35 : RAC Sévère Bas Débit (exclure hyperdébit : anémie, FAV)",
            outcomeTone = FigureTone.ALERT,
            matchColor = FigRed,
            continueLabel = "NON (Gm < 40 & Vmax < 4)"
        )
        FlowThreeBranchRow(
            labels = listOf("IVS > 35 mL/m²\n(Débit Normal)", "IVS ≤ 35 & FEVG < 50%\n(LFLG Classique - D2)", "IVS ≤ 35 & FEVG ≥ 50%\n(LFLG Paradoxal - D3)"),
            colors = listOf(FigGreen, FigBlue, FigViolet),
            contents = listOf(
                {
                    FlowBoxNode(
                        "RAC Bas-Gradient à Débit Normal",
                        "Probablement RAC Modéré.\nVérifier mesure DchVG (erreur de carré r²) ou Score Calcique si discordance majeure.",
                        FigureTone.OK
                    )
                },
                {
                    FlowBoxNode(
                        "Écho Dobutamine Faible Dose (5→20 µg/kg/min)",
                        "• ΔVES ≥ 20% & AVA ≤ 1.0 + Vmax ≥ 4 → Vrai RAC Sévère\n• ΔVES ≥ 20% & AVA > 1.0 → Pseudo-sévère\n• Absence réserve → Scanner Calcique !",
                        FigureTone.INFO
                    )
                },
                {
                    FlowBoxNode(
                        "Scanner Cardiaque Score Calcique (Agatston)",
                        "Valider sous contrôle HTA :\n• Homme : ≥ 2000 (probable) / ≥ 3000 (quasi-certain)\n• Femme : ≥ 1200 (probable) / ≥ 1600 (quasi-certain)",
                        FigureTone.VIOLET
                    )
                }
            )
        )
        Spacer(Modifier.height(6.dp))
        FigureMatrixRow(
            listOf("Critère ASE/EACVI", "Léger", "Modéré", "Sévère"),
            listOf(Color(0xFF0F172A), Color(0xFFDCFCE7), Color(0xFFFEF3C7), Color(0xFFFEE2E2)),
            listOf(Color.White, FigGreen, FigAmber, FigRed),
            isHeader = true
        )
        FigureMatrixRow(
            listOf("Vmax (m/s) / ΔPmoy", "2.6–2.9 / < 20", "3.0–3.9 / 20–39", "≥ 4.0 / ≥ 40 mmHg"),
            listOf(Color(0xFFF1F5F9), Color.White, Color.White, Color(0xFFFFF5F5))
        )
        FigureMatrixRow(
            listOf("AVA / Indexée / DVI", "> 1.5 / > 0.85 / > 0.5", "1.0–1.5 / 0.6–0.85 / 0.25–0.5", "≤ 1.0 cm² / ≤ 0.6 / < 0.25"),
            listOf(Color(0xFFF1F5F9), Color.White, Color.White, Color(0xFFFFF5F5))
        )
    }
}

@Composable
private fun EchoMitralStenosisFigure() {
    AlgorithmFigureFrame(
        "Algorithme ASE / EACVI — Rétrécissement Mitral & Faisabilité CMP",
        "Baumgartner EACVI / ASE & ESC VHD",
        FigBlue,
        minDiagramWidth = 500.dp
    ) {
        FlowBoxNode(
            "Planimétrie 2D/3D (Référence Or) + PHT (220 / T1/2) + Équation de Continuité",
            "RM Significatif : Surface ≤ 1.5 cm² (≤ 1.0 cm² très sévère) • ΔP moy ≥ 10 mmHg (FC 60-80 bpm)",
            FigureTone.NAVY
        )
        FlowDownArrow("Patient Symptomatique (ou asympto. mais PAPs > 50 / haut risque embolique) ?")
        FlowDecisionNode("Score de Wilkins ≤ 8 (ou Cormier I) & Absence de Thrombus OG à l'ETO & IM < Grade 2 ?")
        FlowTwoBranchRow(
            leftLabel = "OUI (Anatomie Favorable)",
            rightLabel = "NON (Contre-Indication CMP)",
            leftColor = FigGreen,
            rightColor = FigRed,
            leftContent = {
                FlowBoxNode(
                    "Commissurotomie Mitrale Percutanée (CMP)",
                    "Traitement de 1ère intention (ballonnet d'Inoue)\nSi thrombus auriculicule gauche résolu après 3 sem d'AVK → réévaluer ETO",
                    FigureTone.OK
                )
            },
            rightContent = {
                FlowBoxNode(
                    "Chirurgie Valvulaire (RVM)",
                    "Calcifications commissurales bicommissurales, fusion cordage sévère (Wilkins > 8-10), IM associée ≥ 2+",
                    FigureTone.ALERT
                )
            }
        )
        Spacer(Modifier.height(6.dp))
        FigureMatrixRow(
            listOf("Paramètre ASE/EACVI", "Léger", "Modéré (Progressif)", "Sévère"),
            listOf(Color(0xFF0F172A), Color(0xFFDCFCE7), Color(0xFFFEF3C7), Color(0xFFFEE2E2)),
            listOf(Color.White, FigGreen, FigAmber, FigRed),
            isHeader = true
        )
        FigureMatrixRow(
            listOf("Surface Mitrale (cm²)", "> 1.5 cm²", "1.0 – 1.5 cm²", "≤ 1.5 cm² (≤ 1.0 critique)"),
            listOf(Color(0xFFF1F5F9), Color.White, Color.White, Color(0xFFFFF5F5))
        )
        FigureMatrixRow(
            listOf("ΔPmoy / PAPs (mmHg)", "< 5 / < 30", "5 – 10 / 30 – 50", "> 10 (à 60-80 bpm) / > 50"),
            listOf(Color(0xFFF1F5F9), Color.White, Color.White, Color(0xFFFFF5F5))
        )
    }
}

@Composable
private fun EchoPisaAndRegurgFigure() {
    AlgorithmFigureFrame(
        "Schéma Géométrique PISA & Critères Intégrés ASE 2017 / EACVI 2022 (IM & IA)",
        "Zoghbi et al. ASE 2017 & Lancellotti EACVI 2022",
        FigBlue,
        minDiagramWidth = 520.dp
    ) {
        // Grand Schéma Géométrique PISA + Vena Contracta
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.2.dp, Color(0xFF38BDF8))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(width = 186.dp, height = 160.dp)) {
                    val w = size.width
                    val h = size.height
                    val cx = w * 0.50f
                    val orificeY = h * 0.44f
                    val gap = 9.dp.toPx()

                    // Valve leaflets angled gently
                    drawLine(Color(0xFFCBD5E1), Offset(w * 0.06f, orificeY - 8.dp.toPx()), Offset(cx - gap, orificeY), strokeWidth = 3.6.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(Color(0xFFCBD5E1), Offset(cx + gap, orificeY), Offset(w * 0.94f, orificeY - 8.dp.toPx()), strokeWidth = 3.6.dp.toPx(), cap = StrokeCap.Round)

                    // Concentric flow convergence hemispheres
                    val r1 = 52.dp.toPx()
                    val r2 = 34.dp.toPx()
                    drawArc(
                        color = Color(0xFF38BDF8),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - r1, orificeY - r1),
                        size = Size(r1 * 2, r1 * 2),
                        style = Stroke(width = 2.6.dp.toPx())
                    )
                    drawArc(
                        color = Color(0xFFFBBF24),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - r2, orificeY - r2),
                        size = Size(r2 * 2, r2 * 2),
                        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f)))
                    )
                    // Radius r line from orifice center to outer aliasing shell
                    drawLine(Color(0xFFF43F5E), Offset(cx, orificeY), Offset(cx + r1 * 0.71f, orificeY - r1 * 0.70f), strokeWidth = 2.8.dp.toPx())

                    // Vena Contracta narrow neck
                    drawLine(Color(0xFF34D399), Offset(cx - gap, orificeY + 4.dp.toPx()), Offset(cx + gap, orificeY + 4.dp.toPx()), strokeWidth = 2.6.dp.toPx())

                    // Regurgitant jet plume into receiving chamber
                    val jet = Path().apply {
                        moveTo(cx - gap * 0.65f, orificeY + 2.dp.toPx())
                        lineTo(cx - 42.dp.toPx(), h * 0.96f)
                        lineTo(cx + 42.dp.toPx(), h * 0.96f)
                        lineTo(cx + gap * 0.65f, orificeY + 2.dp.toPx())
                        close()
                    }
                    drawPath(jet, color = Color(0xFFEF4444).copy(alpha = 0.58f))
                    drawCircle(Color.White, radius = 3.5.dp.toPx(), center = Offset(cx, orificeY))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ZONE DE CONVERGENCE (PISA)", color = Color(0xFF38BDF8), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text("• Aligner ligne de base vers le jet (Va = 30-40 cm/s)", color = Color(0xFFE2E8F0), fontSize = 11.sp)
                    Text("• r (rouge) = rayon de l'hémisphère en mésosystole", color = Color(0xFFFDA4AF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("• VC (vert) = Vena Contracta au collet en zoom", color = Color(0xFF6EE7B7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Surface(color = Color(0xFF1E293B), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFF475569))) {
                        Text(
                            "Débit régurg. = 2π × r² × Va\nEROA (SOR) = (2πr² × Va) / Vmax\nVolume Régurg. (RVol) = EROA × ITV_jet",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
        FlowDownArrow("Approche Intégrée ASE : Signes Spécifiques de Régurgitation SÉVÈRE")
        FlowTwoBranchRow(
            leftLabel = "INSUFFISANCE MITRALE (IM Sévère)",
            rightLabel = "INSUFFISANCE AORTIQUE (IA Sévère)",
            leftColor = FigRed,
            rightColor = FigAmber,
            leftContent = {
                FlowBoxNode(
                    "VC ≥ 0.7 cm (ou Biplane ≥ 0.8 cm)",
                    "• Primaire : EROA ≥ 40 mm² | RVol ≥ 60 mL\n• Secondaire : EROA ≥ 30–40 mm² (COAPT)\n• Inversion systolique Veines Pulmonaires\n• E-onde mitrale > 1.2–1.5 m/s + capucine/flail",
                    FigureTone.ALERT
                )
            },
            rightContent = {
                FlowBoxNode(
                    "VC ≥ 0.6 cm | Largeur Jet / DchVG ≥ 65%",
                    "• EROA ≥ 30 mm² | RVol ≥ 60 mL | FR ≥ 50%\n• PHT < 200 ms (pente rapide > 3 m/s²)\n• Reflux holodiastolique Aorte Descendante\n  (VTD ≥ 20 cm/s) + Dilatation VG",
                    FigureTone.WARN
                )
            }
        )
    }
}

@Composable
private fun EchoTricuspidTriScoreFigure() {
    AlgorithmFigureFrame(
        "Classification Étendue 5 Grades de l'IT (ASE/EACVI) & Stratégie TRI-SCORE",
        "Hahn / Zoghbi ASE-EACVI 2022-2023",
        FigViolet,
        minDiagramWidth = 540.dp
    ) {
        FlowBoxNode(
            "Évaluation Multi-Paramétrique Complète de la Valve Tricuspide & VD",
            "VC Biplane + PISA (facteur d'angle si feuillet tenté) + 3D VCA + Flux Veines Sus-Hépatiques",
            FigureTone.NAVY
        )
        Spacer(Modifier.height(6.dp))
        FigureMatrixRow(
            listOf("Critère ASE/EACVI", "Modérée", "Sévère (III)", "Massive (IV)", "Torrentielle (V)"),
            listOf(Color(0xFF0F172A), Color(0xFFEFF6FF), Color(0xFFFEF3C7), Color(0xFFFEE2E2), Color(0xFFF3E8FF)),
            listOf(Color.White, FigBlue, FigAmber, FigRed, FigViolet),
            isHeader = true
        )
        FigureMatrixRow(
            listOf("Vena Contracta (cm)", "0.30 – 0.69", "0.70 – 1.39", "1.40 – 2.09", "≥ 2.10 cm"),
            listOf(Color(0xFFF1F5F9), Color.White, Color(0xFFFFFBEB), Color(0xFFFEF2F2), Color(0xFFF5F3FF))
        )
        FigureMatrixRow(
            listOf("EROA PISA (mm²)", "20 – 39", "40 – 59", "60 – 79", "≥ 80 mm²"),
            listOf(Color(0xFFF1F5F9), Color.White, Color(0xFFFFFBEB), Color(0xFFFEF2F2), Color(0xFFF5F3FF))
        )
        FigureMatrixRow(
            listOf("3D VCA / EROA (mm²)", "—", "75 – 94", "95 – 114", "≥ 115 mm²"),
            listOf(Color(0xFFF1F5F9), Color.White, Color(0xFFFFFBEB), Color(0xFFFEF2F2), Color(0xFFF5F3FF))
        )
        FigureMatrixRow(
            listOf("Veines Hépatiques", "Émoussé S", "Inversion Systolique", "Inversion Holosyst.", "Inversion Syst. Majeure"),
            listOf(Color(0xFFF1F5F9), Color.White, Color(0xFFFFFBEB), Color(0xFFFEF2F2), Color(0xFFF5F3FF))
        )
        FlowDownArrow("Score Risque Chirurgical TRI-SCORE (0-12 pts)")
        FlowThreeBranchRow(
            labels = listOf("≤ 3 pts (Bas)", "4 – 5 pts (Interm.)", "≥ 6 pts (Élevé)"),
            colors = listOf(FigGreen, FigAmber, FigRed),
            contents = listOf(
                { FlowBoxNode("Chirurgie Tricuspide", "Mortalité hosp. < 5%", FigureTone.OK) },
                { FlowBoxNode("Heart Team", "Chirurgie vs TEER (TriClip)", FigureTone.WARN) },
                { FlowBoxNode("Haut Risque Chir.", "Discuter TEER / TTVR (Evoque)", FigureTone.ALERT) }
            )
        )
    }
}

@Composable
private fun EchoAorticProsthesisFigure() {
    AlgorithmFigureFrame(
        "Algorithme ASE / EACVI 2024 — Prothèse Valvulaire Aortique (SAVR / TAVI)",
        "Zoghbi et al. JASE 2024 Guidelines",
        FigBlue,
        minDiagramWidth = 520.dp
    ) {
        FlowBoxNode(
            "Vmax ≥ 3.0 m/s  OU  Gradient Moyen ≥ 20 mmHg  OU  DVI < 0.30",
            "Comparer impérativement à l'ETT de référence post-implantation (Empreinte Prothétique)",
            FigureTone.NAVY
        )
        FlowDownArrow("Étape 1 : Calculer DVI = ITV_DchVG / ITV_Ao + Mesurer Temps d'Accélération (AT)")
        FlowCascadeDecisionRow(
            question = "DVI ≥ 0.30 ET Contour Triangulaire (AT < 80 ms) ?",
            matchLabel = "OUI",
            outcomeTitle = "Pas de Sténose Prothétique",
            outcomeDetail = "Rechercher Hyperdébit, Anémie, Sepsis ou Fuite Prothétique/PVL (ETO)",
            outcomeTone = FigureTone.OK,
            matchColor = FigGreen,
            continueLabel = "NON (DVI < 0.30)"
        )
        FlowTwoBranchRow(
            leftLabel = "Contour Arrondi • AT ≥ 100 ms\nDVI < 0.25 • Mouvement anormal",
            rightLabel = "Contour Triangulaire • AT < 100 ms\nFeuillets/Disques normaux • DVI ≥ 0.25",
            leftColor = FigRed,
            rightColor = FigAmber,
            leftContent = {
                FlowBoxNode(
                    "Obstruction Prothétique Vraie",
                    "• Thrombose aiguë/subaiguë (HALT/HAM)\n• Pannus ou Dégénérescence (SVD)\n→ ETO + Scanner 4D en urgence",
                    FigureTone.ALERT
                )
            },
            rightContent = {
                FlowBoxNode(
                    "Mismatch Patient-Prothèse (PPM)",
                    "Comparer SOEi (EOA / SC) :\n• Modéré : 0.65 – 0.85 cm²/m² (≤ 0.70 si IMC ≥ 30)\n• Sévère : ≤ 0.65 cm²/m² (≤ 0.55 si IMC ≥ 30)",
                    FigureTone.WARN
                )
            }
        )
    }
}

@Composable
private fun EchoMitralProsthesisFigure() {
    AlgorithmFigureFrame(
        "Algorithme ASE / EACVI 2024 — Prothèse Valvulaire Mitrale & Fuite PVL",
        "Zoghbi et al. JASE 2024 Guidelines",
        FigBlue,
        minDiagramWidth = 520.dp
    ) {
        FlowBoxNode(
            "Vmax E ≥ 1.9 m/s  OU  ΔP moyen ≥ 5–6 mmHg  OU  Ratio ITV_VM / ITV_DchVG ≥ 2.2",
            "Attention à la fréquence cardiaque (corréler à l'intervalle R-R) et aux ombres acoustiques en ETT",
            FigureTone.NAVY
        )
        FlowDownArrow("Étape 1 : Ratio VTI = ITV_Prothèse / ITV_DchVG")
        FlowCascadeDecisionRow(
            question = "Ratio ITV < 2.2 (et PHT < 130 ms & ΔPmoy < 5) ?",
            matchLabel = "OUI",
            outcomeTitle = "Normofonction Prothétique",
            outcomeDetail = "Si symptômes persistants : vérifier hyperdébit ou ETO 3D",
            outcomeTone = FigureTone.OK,
            matchColor = FigGreen,
            continueLabel = "NON (Ratio ≥ 2.2)"
        )
        FlowTwoBranchRow(
            leftLabel = "PHT ≥ 200 ms + EOA réduite\nMobilité réduite à l'ETO",
            rightLabel = "PHT < 130 ms + Onde E ≥ 2.2 m/s\nRatio VTI ≥ 2.5 + Feuillets normaux",
            leftColor = FigRed,
            rightColor = FigAmber,
            leftContent = {
                FlowBoxNode(
                    "Sténose / Thrombose Prothèse",
                    "• Thrombose obstructive / Pannus / SVD\n→ ETO + Radioscopie (mécanique) + Scanner 4D",
                    FigureTone.ALERT
                )
            },
            rightContent = {
                FlowBoxNode(
                    "Fuite Prothétique / PVL Occulte !",
                    "L'oreillette gauche masque le jet couleur en ETT !\n→ ETO 3D OBLIGATOIRE (localisation horaire PVL)",
                    FigureTone.WARN
                )
            }
        )
    }
}

@Composable
private fun EchoRestrictiveVsConstrictiveFigure() {
    AlgorithmFigureFrame(
        "Algorithme ASE / Mayo Clinic — Péricardite Constrictive (PC) vs Cardiomyopathie Restrictive (CMR)",
        "Klein ASE Pericardial / Welch et al. Mayo Clinic",
        FigTeal,
        minDiagramWidth = 520.dp
    ) {
        FlowBoxNode(
            "Dilatation Bi-atriale + VCI Pléthorique (> 21 mm) + Profil Mitral Restrictif (E/A > 2, TD < 150 ms)",
            tone = FigureTone.NAVY
        )
        FlowDownArrow("Étape 1 (Critère Maître ASE / Mayo)")
        FlowCascadeDecisionRow(
            question = "Respiration-Related Septal Shift (Septal Bounce) présent ?",
            matchLabel = "NON",
            outcomeTitle = "Cardiomyopathie Restrictive Probable",
            outcomeDetail = "Rechercher Amylose (Cherry-on-Top GLS), Sarcoïdose, Fibrose Endomyocardique",
            outcomeTone = FigureTone.ALERT,
            matchColor = FigRed,
            continueLabel = "OUI (Étape 2)"
        )
        FlowTwoBranchRow(
            leftLabel = "e' médial ≥ 9 cm/s\n(Annulus Reversus : e' med > e' lat)",
            rightLabel = "e' médial < 7 cm/s",
            leftColor = FigGreen,
            rightColor = FigAmber,
            leftContent = {
                FlowBoxNode(
                    "PÉRICARDITE CONSTRICTIVE (Sp 97%)",
                    "Confirmée si ≥ 1 signe supplémentaire :\n• Reflux télédiastolique expiratoire VSH ≥ 0.79\n• Variation respiratoire onde E ≥ 25% (mitrale) / ≥ 40% (trIC)\n• Péricarde épaissi/calcifié (Scanner) → Péricardectomie",
                    FigureTone.OK
                )
            },
            rightContent = {
                FlowBoxNode(
                    "Atteinte Mixte Myo-Péricardique",
                    "Post-radique ou chirurgie cardiaque antérieure :\n→ Cathétérisme D/G simultané (Égalisation PTD & Dip-Plateau)",
                    FigureTone.WARN
                )
            }
        )
    }
}

@Composable
private fun EchoDiastologyFigure() {
    AlgorithmFigureFrame(
        "Algorithmes ASE / EACVI 2016 — Dysfonction Diastolique (A) & Pressions de Remplissage (B)",
        "Nagueh et al. JASE / EHJCI 2016",
        FigBlue,
        minDiagramWidth = 540.dp
    ) {
        // Schéma tracés E/A et e' ASE
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0F172A)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("PROGRESSION DES ONDES MITRALES (E / A)", color = Color(0xFF38BDF8), fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Normal : E > A (0.8–1.5), e' normal  |  Grade I : E ≤ 0.8 A (E ≤ 50), LAP Normale\nGrade II (Pseudonormal) : 0.8 < E/A < 2 + ≥ 2 critères (+), LAP ↑  |  Grade III : E/A ≥ 2, DT < 160 ms, LAP ↑↑",
                        color = Color(0xFFE2E8F0),
                        fontSize = 10.sp,
                        lineHeight = 13.5.sp
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))

        // PARTIE A : FEVG NORMALE
        FlowBoxNode(
            "ALGORITHME A — Diagnostic chez le Patient à FEVG Normale (≥ 50%)",
            "4 Critères : ① E/e' moy > 14  •  ② e' sept < 7 ou e' lat < 10 cm/s  •  ③ Vmax IT > 2.8 m/s  •  ④ LAVi > 34 mL/m²",
            FigureTone.NAVY
        )
        FlowDownArrow("Nombre de critères positifs")
        FlowThreeBranchRow(
            labels = listOf("< 50% (0 ou 1/4)", "50% (2/4)", "> 50% (3 ou 4/4)"),
            colors = listOf(FigGreen, FigAmber, FigRed),
            contents = listOf(
                { FlowBoxNode("Fonction Diastolique Normale", tone = FigureTone.OK) },
                { FlowBoxNode("Indéterminée", "Utiliser Strain OG / Pulm. / Valsalva", FigureTone.WARN) },
                { FlowBoxNode("Dysfonction Diastolique", "Passer à l'Algorithme B ci-dessous", FigureTone.ALERT) }
            )
        )

        FlowDownArrow("ALGORITHME B — FEVG Abaissée (< 50%) ou Cardiopathie / Dysfonction Connue")
        FlowThreeBranchRow(
            labels = listOf("E/A ≤ 0.8 & E ≤ 50 cm/s", "E/A ≤ 0.8 & E > 50  OU  0.8 < E/A < 2.0", "E/A ≥ 2.0"),
            colors = listOf(FigGreen, FigAmber, FigRed),
            contents = listOf(
                {
                    FlowBoxNode("GRADE I", "PRVG / LAP Normales", FigureTone.OK)
                },
                {
                    FlowBoxNode(
                        "Tester 3 Critères :",
                        "1. E/e' moy > 14\n2. Vmax IT > 2.8 m/s\n3. LAVi > 34 mL/m²\n\n• 0-1/3 (+) → GRADE I\n• 2-3/3 (+) → GRADE II (LAP ↑)\n• Si 2 dispos & 1(+) → VP S/D < 1 ou Ar-A > 30ms",
                        FigureTone.WARN
                    )
                },
                {
                    FlowBoxNode("GRADE III", "PRVG / LAP Élevées\nTester réversibilité au Valsalva", FigureTone.ALERT)
                }
            )
        )
    }
}

@Composable
private fun EchoAndCmpAmyloidFigure() {
    AlgorithmFigureFrame(
        "Amylose Cardiaque — Bull's-Eye GLS (Apical Sparing) & Algorithme Gillmore",
        "ASE / EACVI 2021 Multimodality & ESC",
        FigViolet,
        minDiagramWidth = 520.dp
    ) {
        // 17-Segment GLS Bull's-Eye Canvas Plot ("Cherry-on-Top")
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.2.dp, Color(0xFFA78BFA))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(164.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = size.minDimension * 0.48f

                    // Basal ring (pale pink = severely impaired -5 to -7%)
                    val basalStroke = maxR * 0.27f
                    val basalR = maxR - basalStroke / 2f
                    drawCircle(color = Color(0xFFFEE2E2), radius = basalR, center = Offset(cx, cy), style = Stroke(width = basalStroke))

                    // Mid ring (salmon = impaired -10 to -12%)
                    val midStroke = maxR * 0.27f
                    val midR = maxR - basalStroke - midStroke / 2f
                    drawCircle(color = Color(0xFFFCA5A5), radius = midR, center = Offset(cx, cy), style = Stroke(width = midStroke))

                    // Apical ring (crimson = preserved -18%)
                    val apicalOuter = maxR - basalStroke - midStroke
                    val apexCapR = maxR * 0.19f
                    val apicalStroke = apicalOuter - apexCapR
                    val apicalR = apexCapR + apicalStroke / 2f
                    drawCircle(color = Color(0xFFDC2626), radius = apicalR, center = Offset(cx, cy), style = Stroke(width = apicalStroke))

                    // Center Apical Cap (deep cherry-on-top -22%)
                    drawCircle(color = Color(0xFF991B1B), radius = apexCapR, center = Offset(cx, cy))

                    // Radial dividers (6 basal/mid segments, 4 apical segments)
                    for (deg in listOf(0, 60, 120, 180, 240, 300)) {
                        val rad = deg * PI.toFloat() / 180f
                        val x1 = cx + cos(rad) * apicalOuter
                        val y1 = cy + sin(rad) * apicalOuter
                        val x2 = cx + cos(rad) * maxR
                        val y2 = cy + sin(rad) * maxR
                        drawLine(Color(0xFF0F172A), Offset(x1, y1), Offset(x2, y2), strokeWidth = 1.6.dp.toPx())
                    }
                    for (deg in listOf(45, 135, 225, 315)) {
                        val rad = deg * PI.toFloat() / 180f
                        val x1 = cx + cos(rad) * apexCapR
                        val y1 = cy + sin(rad) * apexCapR
                        val x2 = cx + cos(rad) * apicalOuter
                        val y2 = cy + sin(rad) * apicalOuter
                        drawLine(Color(0xFF0F172A), Offset(x1, y1), Offset(x2, y2), strokeWidth = 1.6.dp.toPx())
                    }
                    // Ring borders
                    listOf(maxR, maxR - basalStroke, apicalOuter, apexCapR).forEach { r ->
                        drawCircle(Color(0xFF0F172A), radius = r, center = Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("BULL'S-EYE GLS 17 SEGMENTS (« CHERRY-ON-TOP »)", color = Color(0xFFC4B5FD), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                    Text("• Rouge Foncé (Apex) : Strain préservé (−18% à −23%)", color = Color(0xFFFCA5A5), fontSize = 10.8.sp, fontWeight = FontWeight.Bold)
                    Text("• Rose Pâle (Base) : Strain effondré (−4% à −8%)", color = Color(0xFFFEE2E2), fontSize = 10.8.sp, fontWeight = FontWeight.Bold)
                    Surface(color = Color(0xFF1E293B), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            "Ratio Épargne Apicale = Apex / (Base + Moy) > 1.0 (Sp 92%)\nScore IWT ≥ 8 pts | Ratio FEVG / |GLS| (EFSR) > 4.1",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                }
            }
        }
        FlowDownArrow("Algorithme Non Invasif de Gillmore (Bilan Parallèle OBLIGATOIRE)")
        FlowTwoBranchRow(
            leftLabel = "Scintigraphie Osseuse (DPD/PYP/HMDP)",
            rightLabel = "Recherche Protéines Monoclonales (AL !)",
            leftColor = FigBlue,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Grade 2 ou 3 de Perugini", "Fixation myocardique ≥ os costal", FigureTone.INFO) },
            rightContent = { FlowBoxNode("Électrophorèse + IFE Sang/Urines + Ratio κ/λ", "Indispensable pour exclure AL", FigureTone.WARN) }
        )
        FlowDownArrow("Interprétation Finale")
        FlowTwoBranchRow(
            leftLabel = "Grade 2-3 ET IFE/FLC Négatives",
            rightLabel = "Pic Monoclonal ou Ratio κ/λ Anormal",
            leftColor = FigGreen,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Amylose ATTR Confirmée SANS Biopsie", "Génétique gène TTR + Tafamidis", FigureTone.OK) },
            rightContent = { FlowBoxNode("URGENCE HÉMATOLOGIE (Amylose AL ?)", "Biopsie (graisse/endomyocardique) + Chimiothérapie", FigureTone.ALERT) }
        )
    }
}

@Composable
private fun EchoPulmonaryHypertensionFigure() {
    AlgorithmFigureFrame(
        "Algorithme ASE / ESC-ERS 2022 — Probabilité d'HTAP & Quantification VD",
        "Humbert ESC/ERS 2022 & Rudski / Lang ASE-EACVI",
        FigBlue,
        minDiagramWidth = 540.dp
    ) {
        FlowBoxNode(
            "Signes Échocardiographiques Indirects (3 Catégories) : A. Ventricules (VD/VG > 1.0, EI > 1.1) • B. AP (RVOT AT < 105 ms / Notch, IP précoce > 2.2, AP > 25 mm) • C. VCI/OD (VCI > 21 mm + <50%, Surface OD > 18 cm²)",
            tone = FigureTone.NAVY
        )
        Spacer(Modifier.height(6.dp))
        FigureMatrixRow(
            listOf("Vmax IT (TRV)", "Absence de signes (< 2 Cat.)", "Présence signes dans ≥ 2 Catégories"),
            listOf(Color(0xFF0F172A), Color(0xFFE0F2FE), Color(0xFFFEF2F2)),
            listOf(Color.White, FigBlue, FigRed),
            isHeader = true
        )
        FigureMatrixRow(
            listOf("≤ 2.8 m/s (ou non mes.)", "FAIBLE Probabilité", "INTERMÉDIAIRE"),
            listOf(Color(0xFFF1F5F9), Color(0xFFECFDF5), Color(0xFFFFFBEB)),
            listOf(FigNavy, FigGreen, FigAmber)
        )
        FigureMatrixRow(
            listOf("2.9 – 3.4 m/s", "INTERMÉDIAIRE", "HAUTE Probabilité"),
            listOf(Color(0xFFF1F5F9), Color(0xFFFFFBEB), Color(0xFFFEF2F2)),
            listOf(FigNavy, FigAmber, FigRed)
        )
        FigureMatrixRow(
            listOf("> 3.4 m/s", "HAUTE Probabilité", "HAUTE Probabilité"),
            listOf(Color(0xFFF1F5F9), Color(0xFFFEF2F2), Color(0xFFFEF2F2)),
            listOf(FigNavy, FigRed, FigRed)
        )
        FlowDownArrow("Seuils Pathologiques ASE/EACVI de Dysfonction VD & Couplage VD-AP")
        FlowBoxNode(
            "TAPSE < 17 mm  •  Onde S' Tricuspide < 9.5 cm/s  •  FAC VD < 35%  •  Strain Paroi Libre VD < 20%  •  Couplage TAPSE / PAPs < 0.31 mm/mmHg",
            tone = FigureTone.INFO
        )
    }
}

@Composable
private fun EchoAortaDissectionFigure() {
    AlgorithmFigureFrame(
        "Mesure ASE / EACVI de l'Aorte Thoracique & Dissection Stanford A vs B",
        "Goldstein / Lang ASE-EACVI & ESC Aorta 2024",
        FigRed,
        minDiagramWidth = 520.dp
    ) {
        // Schéma anatomique ASE Leading-Edge to Leading-Edge en Télédiastole
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.2.dp, Color(0xFFF87171))
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.size(width = 178.dp, height = 132.dp)) {
                    val w = size.width
                    val h = size.height
                    val topWall = Path().apply {
                        moveTo(w * 0.08f, h * 0.32f)
                        lineTo(w * 0.24f, h * 0.32f)
                        quadraticTo(w * 0.38f, h * 0.14f, w * 0.54f, h * 0.28f)
                        lineTo(w * 0.92f, h * 0.22f)
                    }
                    val botWall = Path().apply {
                        moveTo(w * 0.08f, h * 0.68f)
                        lineTo(w * 0.24f, h * 0.68f)
                        quadraticTo(w * 0.38f, h * 0.86f, w * 0.54f, h * 0.72f)
                        lineTo(w * 0.92f, h * 0.78f)
                    }
                    drawPath(topWall, Color(0xFFE2E8F0), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(botWall, Color(0xFFE2E8F0), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                    // Measurement callout lines: Annulus (inner-inner systole), Sinus of Valsalva, STJ, Tubular Ascending
                    drawLine(Color(0xFF34D399), Offset(w * 0.24f, h * 0.32f), Offset(w * 0.24f, h * 0.68f), 2.2.dp.toPx())
                    drawLine(Color(0xFF38BDF8), Offset(w * 0.39f, h * 0.19f), Offset(w * 0.39f, h * 0.81f), 2.2.dp.toPx())
                    drawLine(Color(0xFFFBBF24), Offset(w * 0.54f, h * 0.28f), Offset(w * 0.54f, h * 0.72f), 2.2.dp.toPx())
                    drawLine(Color(0xFFF43F5E), Offset(w * 0.78f, h * 0.24f), Offset(w * 0.78f, h * 0.76f), 2.2.dp.toPx())
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("CONVENTION ASE / EACVI (PLAX)", color = Color(0xFFFCA5A5), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                    Text("• Anneau (vert) : Bord interne-interne en mésosystole", color = Color(0xFF6EE7B7), fontSize = 10.5.sp)
                    Text("• Sinus de Valsalva (bleu) : Leading-Edge à Leading-Edge (Télédiastole)", color = Color(0xFF7DD3FC), fontSize = 10.5.sp)
                    Text("• Jonction Sino-Tubulaire (jaune) & Aorte Ascendante (rouge)", color = Color(0xFFFDE68A), fontSize = 10.5.sp)
                    Text("• Indice de Svensson = Aire Ao (cm²) / Taille (m) > 10", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        FlowDownArrow("Urgence Aortique Aiguë : Flap Intimal / Hématome Intramural (ETO / AngioTDM)")
        FlowTwoBranchRow(
            leftLabel = "STANFORD TYPE A (Aorte Ascendante)",
            rightLabel = "STANFORD TYPE B (Épargne Asc.)",
            leftColor = FigRed,
            rightColor = FigAmber,
            leftContent = { FlowBoxNode("CHIRURGIE EN EXTRÊME URGENCE", "PAS cible 100-120 mmHg (Esmolol puis Nicardipine) • Vérifier IA aiguë / Tamponnade", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("Traitement Médical (TEVAR si compliquée)", "B-bloquant IV d'abord (FC < 60 bpm) puis Nicardipine", FigureTone.WARN) }
        )
        FlowDownArrow("Seuils Chirurgicaux Chroniques (Aorte Ascendante)")
        FlowBoxNode("≥ 55 mm (Général) • ≥ 50 mm (Bicuspidie + FDR) • ≥ 45 mm (Marfan / Loeys-Dietz) • Ratio Svensson > 10", tone = FigureTone.INFO)
    }
}

@Composable
private fun EchoEndocarditisFigure() {
    AlgorithmFigureFrame(
        "Endocardite Infectieuse ESC / EACVI 2023 — Critères Écho & Chirurgie",
        "ESC IE 2023 & Habib EACVI",
        FigBlue,
        minDiagramWidth = 500.dp
    ) {
        FlowBoxNode(
            "ETO Systématique si Suspicions EI, Prothèse, Dispositif ou Bactériémie à S. aureus / Entérocoque",
            "Répéter ETT/ETO à J5-J7 si initiale négative mais forte suspicion clinique",
            FigureTone.NAVY
        )
        FlowDownArrow("3 Critères Majeurs d'Intervention Chirurgicale Précoce")
        FlowThreeBranchRow(
            labels = listOf("Hémodynamique", "Infectieuse Non Contrôlée", "Prévention Embolique"),
            colors = listOf(FigRed, FigAmber, FigViolet),
            contents = listOf(
                { FlowBoxNode("OAP / Choc", "IA ou IM aiguë sévère / Fistule → URGENCE (< 24h)", FigureTone.ALERT) },
                { FlowBoxNode("Abcès / Faux Anév.", "Hémocs (+) > 7j, Fongique, S. aureus sur prothèse", FigureTone.WARN) },
                { FlowBoxNode("Végétation ≥ 10 mm", "+ Épisode embolique ou IA/IM sévère (ou > 15 mm isolée)", FigureTone.VIOLET) }
            )
        )
    }
}

@Composable
private fun EchoTamponadeShockPocusFigure() {
    AlgorithmFigureFrame(
        "POCUS & Tamponnade ASE / EACVI — Algorithme devant un Choc en Cardiologie",
        "Klein ASE Pericardial & EACVI Consensus",
        FigRed,
        minDiagramWidth = 520.dp
    ) {
        FlowBoxNode(
            "Échoscopie d'Urgence 5 Vues (PLAX, PSAX, 4C, Sous-Costale + VCI) au Lit du Malade (< 3 min)",
            tone = FigureTone.NAVY
        )
        FlowDownArrow("Orientation Immédiate")
        FlowThreeBranchRow(
            labels = listOf("Épanchement + Signes Compression", "VD Dilaté + Septum Paradoxal", "FEVG Effondrée / Complication IDM"),
            colors = listOf(FigRed, FigViolet, FigBlue),
            contents = listOf(
                {
                    FlowBoxNode(
                        "TAMPONNADE (Critères ASE)",
                        "• Collapsus télédiastolique OD + protodiastolique VD\n• Variations respiratoires > 25% (Mitral) / > 40% (Tric)\n• VCI pléthorique > 21 mm (< 50%)\n→ PÉRICARDIOCENTÈSE Échoguidée !",
                        FigureTone.ALERT
                    )
                },
                {
                    FlowBoxNode(
                        "EP GRAVE (Signes VD)",
                        "• Signe de McConnell (apex VD préservé)\n• Signe 60/60 (TAc pulm < 60 ms & PAPs < 60)\n• Thrombus en transit OD/VD\n→ Thrombolyse IV si Choc",
                        FigureTone.VIOLET
                    )
                },
                {
                    FlowBoxNode(
                        "CHOC CARDIOGÉNIQUE",
                        "• ITV sous-aortique < 12-14 cm\n• Rupture septale (CIV) / Pilier IM aiguë\n→ Dobutamine / Nora / Assistance",
                        FigureTone.INFO
                    )
                }
            )
        )
    }
}

@Composable
private fun ForresterHemodynamicQuadrantFigure() {
    AlgorithmFigureFrame(
        "Profils Hémodynamiques Doppler ASE (Forrester / Stevenson — 4 Quadrants)",
        "Nagueh / Porter ASE Hemodynamic Echo",
        FigTeal,
        minDiagramWidth = 520.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Canvas Axis Diagram + Quadrant Cards
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0F172A)
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("← SEC (PCP < 18 • E/e' ≤ 14 • VCI ≤ 21)", color = Color(0xFF38BDF8), fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                            Text("HUMIDE (PCP ≥ 18 • E/e' > 14 • Lignes B) →", color = Color(0xFFFCA5A5), fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FlowBoxNode(
                                        "A • CHAUD & SEC (Compensé)",
                                        "IC ≥ 2.2 | PCP < 18 mmHg\nLVOT VTI ≥ 15 cm | E/e' ≤ 14\n→ État Optimal / Poursuite TT Oral",
                                        FigureTone.OK,
                                        Modifier.weight(1f)
                                    )
                                    FlowBoxNode(
                                        "B • CHAUD & HUMIDE (Congestif)",
                                        "IC ≥ 2.2 | PCP ≥ 18 mmHg\nCongestion sans hypoperfusion\n→ Furosémide IV ± Dérivés Nitrés",
                                        FigureTone.WARN,
                                        Modifier.weight(1f)
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FlowBoxNode(
                                        "L • FROID & SEC (Hypovolémique)",
                                        "IC < 2.2 | PCP < 18 mmHg\nBas Débit sans congestion\n→ Test de remplissage prudent ?",
                                        FigureTone.INFO,
                                        Modifier.weight(1f)
                                    )
                                    FlowBoxNode(
                                        "C • FROID & HUMIDE (Choc Mixte)",
                                        "IC < 2.2 | PCP ≥ 18 | CPO < 0.6 W\nCHOC CARDIOGÉNIQUE\n→ Dobutamine + Nora + Diurétiques / MCS",
                                        FigureTone.ALERT,
                                        Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Text(
                                "↑ CHAUD (IC ≥ 2.2 • ITV ≥ 15 cm)   |   ↓ FROID (IC < 2.2 L/min/m² • ITV < 14 cm • CPO < 0.6 W)",
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// =================================================================================================
// 3. FIGURES ECG (TRACÉS CANVAS MILLIMÉTRÉS AGRANDIS & ORGANIGRAMMES)
// =================================================================================================

@Composable
private fun EcgSgarbossaBarcelonaFigure() {
    AlgorithmFigureFrame("Tracés Sgarbossa / Smith Modifié & Barcelone (BBG / PM)", "NEJM / JAHA", FigAmber, minDiagramWidth = 480.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "1. STE Concordant (+5 pts)",
                subtitle = "ST ≥ +1 mm même sens que QRS (+) → Spécificité > 98%",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, base ->
                drawTracePoints(
                    listOf(
                        0.05f to 0.58f, 0.16f to 0.58f, 0.22f to 0.52f, 0.28f to 0.58f,
                        0.36f to 0.58f, 0.43f to 0.18f, 0.51f to 0.62f, 0.56f to 0.36f,
                        0.76f to 0.34f, 0.88f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
                drawLine(FigRed, Offset(w * 0.56f, base), Offset(w * 0.56f, h * 0.36f), strokeWidth = 2.8.dp.toPx())
            }
            EcgPaperWaveformCard(
                title = "2. Smith ST/S ≤ -0.25",
                subtitle = "STE discordant excessif ≥ 25% de l'onde S (V1-V3)",
                accent = FigAmber,
                modifier = Modifier.weight(1f)
            ) { w, h, base ->
                drawTracePoints(
                    listOf(
                        0.05f to 0.58f, 0.16f to 0.58f, 0.22f to 0.52f, 0.28f to 0.58f,
                        0.35f to 0.58f, 0.42f to 0.92f, 0.50f to 0.33f,
                        0.72f to 0.31f, 0.86f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
                drawLine(FigRed, Offset(w * 0.52f, base), Offset(w * 0.52f, h * 0.33f), strokeWidth = 2.8.dp.toPx())
            }
        }
        FlowDownArrow("Critère Positif (Sgarbossa ≥ 3, Smith ≤ -0.25 ou Barcelone)")
        FlowBoxNode("CORONAROGRAPHIE EN URGENCE (Stratégie STEMI < 60-90 min)", tone = FigureTone.ALERT)
    }
}

@Composable
private fun EcgWideComplexVtFigure() {
    AlgorithmFigureFrame("Algorithme de Brugada (4 Étapes) & Vereckei (aVR) — QRS ≥ 120 ms", "Circulation / Heart Rhythm", FigRed, minDiagramWidth = 460.dp) {
        FlowBoxNode("Tachycardie Régulière à QRS Larges (≥ 120 ms) — A priori = TV jusqu'à preuve du contraire", tone = FigureTone.NAVY)
        FlowDownArrow()
        FlowCascadeDecisionRow("1. Absence de RS en V1-V6 ?", "OUI", "TV (Sp 100%)", outcomeTone = FigureTone.ALERT)
        FlowCascadeDecisionRow("2. Intervalle RS > 100 ms (V1-V6) ?", "OUI", "TV (Sp 98%)", outcomeTone = FigureTone.ALERT)
        FlowCascadeDecisionRow("3. Dissociation AV (P > QRS / Fusions) ?", "OUI", "TV Certaine", outcomeTone = FigureTone.ALERT)
        FlowBoxNode(
            "4. Morphologie V1/V6 (Brugada) ou Algorithme aVR (Vereckei)",
            "Onde R initiale en aVR • r/q > 40 ms • Crochetage S • Vi/Vt ≤ 1 → TV (sinon TSV + Aberrance)",
            FigureTone.WARN
        )
    }
}

@Composable
private fun EcgWellensDeWinterFigure() {
    AlgorithmFigureFrame("Morphologies Ischémiques Critiques — Wellens A/B & de Winter (IVA Prox)", "ESC ACS", FigRed, minDiagramWidth = 520.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "Wellens Type A (~25%)",
                subtitle = "Onde T biphasique (+ / −) en V2-V3",
                accent = FigAmber,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.16f to 0.58f, 0.21f to 0.52f, 0.26f to 0.58f,
                        0.32f to 0.58f, 0.36f to 0.62f, 0.41f to 0.20f, 0.46f to 0.58f,
                        0.55f to 0.58f, 0.62f to 0.40f, 0.72f to 0.78f, 0.84f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Wellens Type B (~75%)",
                subtitle = "T négative profonde symétrique V2-V4",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.16f to 0.58f, 0.21f to 0.52f, 0.26f to 0.58f,
                        0.32f to 0.58f, 0.36f to 0.62f, 0.41f to 0.20f, 0.46f to 0.58f,
                        0.55f to 0.58f, 0.68f to 0.90f, 0.82f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Pattern de Winter",
                subtitle = "Sous-décalage J ascendant + T géante",
                accent = FigViolet,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.16f to 0.58f, 0.21f to 0.52f, 0.26f to 0.58f,
                        0.34f to 0.58f, 0.38f to 0.22f, 0.44f to 0.78f, 0.54f to 0.68f,
                        0.66f to 0.12f, 0.79f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
        }
        FlowDownArrow("DANGER : Sténose Serrée / Occlusion IVA Proximale")
        FlowBoxNode("PAS D'ÉPREUVE D'EFFORT ! Coronarographie URGENTE (< 2h si de Winter ou douleur)", tone = FigureTone.ALERT)
    }
}

@Composable
private fun EcgSmithThreeVarFigure() {
    AlgorithmFigureFrame("Formule de Smith à 3 Variables (V2-V4)", "Ann Emerg Med", FigBlue) {
        FlowBoxNode("Sus-décalage ST Antérieur Subtil (1-2 mm) en V2-V4 sans Ondes Q", tone = FigureTone.NAVY)
        FlowDownArrow("Score = (1.196 × STE60_V3) + (0.059 × QTc) - (0.326 × R_V4)")
        FlowTwoBranchRow(
            leftLabel = "Score > 18.2 (ou 23.4)",
            rightLabel = "Score ≤ 18.2",
            leftContent = { FlowBoxNode("Occlusion IVA (STEMI)", "Activation Cath-Lab !", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("Repolarisation Précoce Bénigne", "Surveillance ECG + Tropo H0/H1", FigureTone.OK) }
        )
    }
}

@Composable
private fun EcgStemiCulpritFigure() {
    AlgorithmFigureFrame("Localisation Topographique de l'Artère Coupable (STEMI)", "ESC Guidelines", FigRed, minDiagramWidth = 500.dp) {
        FlowThreeBranchRow(
            labels = listOf("INFÉRIEUR (II, III, aVF)", "ANTÉRIEUR (V1-V6)", "DIFFUS + aVR ≥ V1"),
            colors = listOf(FigAmber, FigRed, FigViolet),
            contents = listOf(
                { FlowBoxNode("ST↑ DIII > DII & ST↓ DI ?", "OUI → CD (faire V4R !)\nNON & ST↑ I/aVL → Cx", FigureTone.WARN) },
                { FlowBoxNode("ST↑ aVR/aVL + ST↓ III ?", "OUI → IVA Prox (> D1)\nSinon → IVA Moy/Dist", FigureTone.ALERT) },
                { FlowBoxNode("Tronc Commun / Tri", "Risque choc majeur → ETT + Coro rapide", FigureTone.VIOLET) }
            )
        )
    }
}

@Composable
private fun EcgAvBlocksFigure() {
    AlgorithmFigureFrame("Tracés & Conduite — Blocs Auriculo-Ventriculaires", "ESC Pacing 2021", FigBlue, minDiagramWidth = 520.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "Mobitz I (Wenckebach)",
                subtitle = "PR s'allonge puis P bloquée (Nodal, bénin)",
                accent = FigGreen,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.03f to 0.58f, 0.08f to 0.48f, 0.13f to 0.58f, 0.21f to 0.24f, 0.26f to 0.58f,
                        0.37f to 0.48f, 0.43f to 0.58f, 0.58f to 0.24f, 0.64f to 0.58f,
                        0.76f to 0.48f, 0.83f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Mobitz II (Infranodal)",
                subtitle = "PR fixe → P bloquée brutale → PM Urgent !",
                accent = FigAmber,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.03f to 0.58f, 0.08f to 0.48f, 0.13f to 0.58f, 0.19f to 0.22f, 0.25f to 0.58f,
                        0.40f to 0.48f, 0.45f to 0.58f, 0.62f to 0.58f,
                        0.74f to 0.48f, 0.80f to 0.58f, 0.86f to 0.22f, 0.92f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "BAV III (Complet)",
                subtitle = "Dissociation AV totale (P ≠ QRS) → PM / Isuprel",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.48f, 0.10f to 0.58f, 0.22f to 0.20f, 0.30f to 0.58f,
                        0.40f to 0.48f, 0.46f to 0.58f,
                        0.66f to 0.48f, 0.72f to 0.22f, 0.80f to 0.58f, 0.92f to 0.48f
                    ), w, h
                )
            }
        }
        FlowDownArrow()
        FlowBoxNode("Atropine 0.5-1 mg (si nodal) • Isoprénaline PSE / SEES si Mobitz II / BAV III mal toléré → Pace-Maker", tone = FigureTone.ALERT)
    }
}

@Composable
private fun EcgChannelopathiesFigure() {
    AlgorithmFigureFrame("Canalopathies Héréditaires — Brugada & Dysplasie VD (ARVC)", "ESC VA / SCD", FigViolet, minDiagramWidth = 480.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "Brugada Type 1 (Coved)",
                subtitle = "Sus-décalage en dôme ≥ 2 mm + T(-) V1-V2",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.06f to 0.58f, 0.18f to 0.58f, 0.23f to 0.50f, 0.28f to 0.58f,
                        0.36f to 0.58f, 0.41f to 0.18f, 0.50f to 0.26f, 0.62f to 0.74f,
                        0.76f to 0.58f, 0.94f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Brugada Type 2 (Selle) / Epsilon",
                subtitle = "Aspect en selle (< 2 mm) → Test Ajmaline",
                accent = FigAmber,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.06f to 0.58f, 0.18f to 0.58f, 0.23f to 0.50f, 0.28f to 0.58f,
                        0.36f to 0.58f, 0.41f to 0.20f, 0.49f to 0.44f, 0.60f to 0.30f,
                        0.75f to 0.58f, 0.94f to 0.58f
                    ), w, h
                )
            }
        }
        FlowDownArrow()
        FlowBoxNode("Type 1 Spontané + Syncope Arythmique ou ACR → DAI + Éviter Fièvre / Médicaments BrugadaDrugs.org", tone = FigureTone.VIOLET)
    }
}

@Composable
private fun EcgElectrolytesOsbornFigure() {
    AlgorithmFigureFrame("Urgences Métaboliques — Progression HyperK+ & Onde J d'Osborn", "ESC / ACLS", FigRed, minDiagramWidth = 520.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "HyperK+ (T Pointue)",
                subtitle = "K+ > 6 : T ample étroite symétrique",
                accent = FigAmber,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.15f to 0.58f, 0.20f to 0.52f, 0.25f to 0.58f,
                        0.34f to 0.58f, 0.39f to 0.24f, 0.45f to 0.58f,
                        0.55f to 0.58f, 0.63f to 0.12f, 0.72f to 0.58f, 0.95f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "HyperK+ Sévère (Large)",
                subtitle = "K+ > 7.5 : P plate, QRS large / Sinusoïde",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.26f to 0.58f, 0.36f to 0.22f, 0.48f to 0.80f,
                        0.60f to 0.20f, 0.74f to 0.58f, 0.95f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Osborn (Hypothermie)",
                subtitle = "T° < 32°C : Crochetage positif point J",
                accent = FigBlue,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.15f to 0.58f, 0.20f to 0.52f, 0.25f to 0.58f,
                        0.32f to 0.58f, 0.37f to 0.20f, 0.43f to 0.58f,
                        0.48f to 0.34f, 0.54f to 0.58f, 0.68f to 0.48f, 0.82f to 0.58f, 0.95f to 0.58f
                    ), w, h
                )
            }
        }
        FlowDownArrow()
        FlowBoxNode("HyperK+ avec troubles ECG → Gluconate de Calcium 10% (10-20 mL IV) IMMÉDIAT + Insuline-Glucose + Salbutamol", tone = FigureTone.ALERT)
    }
}

@Composable
private fun EcgQtcTorsadesFigure() {
    AlgorithmFigureFrame("Allongement QTc & Prévention Torsades de Pointes", "AHA / Tisdale", FigAmber) {
        FlowBoxNode("QTc ≥ 500 ms OU Augmentation ΔQTc ≥ +60 ms sous traitement", tone = FigureTone.NAVY)
        FlowDownArrow("3 Actions Immédiates")
        FlowBoxNode("1. Arrêt drogues allongeant QT (Amiodarone, Macrolides, Neuroleptiques)\n2. K+ cible ≥ 4.0 mmol/L & Mg²+ ≥ 1.0 mmol/L (Sulfate de Mg 2g IV)\n3. Si Torsades : Isoprénaline PSE ou Overdrive Pacing (FC 90-100/min)", tone = FigureTone.ALERT)
    }
}

@Composable
private fun EcgLvhStrainFigure() {
    AlgorithmFigureFrame("Interprétation HVG Électrique — Surcharge & Strain (ASE/ESC)", "ESC Hypertension", FigBlue) {
        FlowBoxNode("Sokolow-Lyon (SV1 + RV5/6 ≥ 35 mm) OU Cornell (RaVL + SV3 ≥ 28♂ / 20♀)", tone = FigureTone.INFO)
        FlowDownArrow()
        FlowTwoBranchRow(
            leftLabel = "+ Strain (ST↓ + T(-) asymétrique V5-V6)",
            rightLabel = "Sans Strain",
            leftColor = FigRed,
            rightColor = FigGreen,
            leftContent = { FlowBoxNode("Risque Cardiovasculaire Élevé", "Écarter CMH / RAC serré à l'ETT (Masse VG ASE)", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("Faux Positif Possible (Sujet Jeune)", "Confirmer par Masse VG indexée ASE (H > 115, F > 95 g/m²)", FigureTone.OK) }
        )
    }
}

// =================================================================================================
// 4. FIGURES CARDIOMYOPATHIES, CARDIOLOGIE, NÉPHROLOGIE, PNEUMO & SÉMIOLOGIE
// =================================================================================================

@Composable
private fun CmpHcmScdFigure() {
    AlgorithmFigureFrame("Stratification Mort Subite CMH — Score ESC 5 ans & ACC/AHA", "ESC CMP 2023 & ASE HCM", FigRed, minDiagramWidth = 500.dp) {
        FlowBoxNode("CMH Confirmée (Épaisseur ≥ 15 mm à l'ETT/IRM sans cause hypertensive/valvulaire)", "Mesurer Gradient LVOT repos & Valsalva + Diamètre OG ASE + SAM + LGE IRM", FigureTone.NAVY)
        FlowDownArrow("Calcul Risque ESC 5 ans")
        FlowThreeBranchRow(
            labels = listOf("< 4% (Bas)", "4 – 5.9% (Interm.)", "≥ 6% (Élevé)"),
            colors = listOf(FigGreen, FigAmber, FigRed),
            contents = listOf(
                { FlowBoxNode("Pas de DAI d'emblée", "Sauf LGE IRM ≥ 15% ou FEVG < 50% ou anévrisme apical", FigureTone.OK) },
                { FlowBoxNode("DAI à Envisager (IIb)", "Selon LGE IRM, Anévrisme apical, TVNS", FigureTone.WARN) },
                { FlowBoxNode("DAI Recommandé (IIa)", "Prévention primaire + B-bloquant (Vérifier apparentés)", FigureTone.ALERT) }
            )
        )
    }
}

@Composable
private fun CmpDcmArvcLvncFigure() {
    AlgorithmFigureFrame("Algorithme Phénotypique ESC 2023 & ASE — CMD, DVDA & Non-Compaction", "ESC CMP 2023", FigViolet, minDiagramWidth = 500.dp) {
        FlowBoxNode("Dysfonction VG ou VD Inexpliquée hors Coro", tone = FigureTone.NAVY)
        FlowDownArrow("ETT 3D/Strain + IRM Cardiaque (LGE) + Génétique Systématique")
        FlowThreeBranchRow(
            labels = listOf("DVDA / ARVC", "CMD (LMNA / FLNC)", "NCLV (Jenni ASE)"),
            colors = listOf(FigRed, FigBlue, FigViolet),
            contents = listOf(
                { FlowBoxNode("Task Force 2010", "CCVD PLAX/PSAX + FAC ≤ 33% + T(-) V1-V3 → Arrêt Sport + DAI", FigureTone.ALERT) },
                { FlowBoxNode("LGE Septal Médian", "Si LMNA/FLNC/RBM20 → Seuil DAI abaissé !", FigureTone.INFO) },
                { FlowBoxNode("Ratio NC/C > 2.0 (PSAX)", "Rechercher thrombus apical + Anticoag si FEVG < 35%", FigureTone.VIOLET) }
            )
        )
    }
}

@Composable
private fun CmpHfpefAlgorithmFigure() {
    AlgorithmFigureFrame("Algorithme HFA-PEFF en 4 Étapes (Diagnostic HFpEF)", "ESC HFA & ASE", FigViolet, minDiagramWidth = 500.dp) {
        FlowBoxNode("Étape 1 : Symptômes IC + FEVG ≥ 50% + Score H2FPEF", tone = FigureTone.NAVY)
        FlowDownArrow("Étape 2 : Score HFA-PEFF (Paramètres ASE Écho + BNP)")
        FlowThreeBranchRow(
            labels = listOf("0-1 pt", "2 – 4 pts", "5 – 6 pts"),
            colors = listOf(FigGreen, FigAmber, FigRed),
            contents = listOf(
                { FlowBoxNode("HFpEF Improbable", "Chercher cause pulmonaire/autre", FigureTone.OK) },
                { FlowBoxNode("Étape 3 : Test Diastolique", "Écho Effort (E/e'>15 + TR>3.4) ou Cathé Droit effort", FigureTone.WARN) },
                { FlowBoxNode("HFpEF Confirmée", "SGLT2i (Empa/Dapagliflozine) + Étiologie (Amylose ?)", FigureTone.ALERT) }
            )
        )
    }
}

@Composable
private fun CmpTakotsuboVsAcsFigure() {
    AlgorithmFigureFrame("Algorithme InterTAK — Takotsubo vs SCA", "ESC / InterTAK", FigViolet, minDiagramWidth = 460.dp) {
        FlowBoxNode("Douleur Thoracique / Dyspnée + Sus-décalage ST ou Troponine ↑", tone = FigureTone.NAVY)
        FlowDownArrow()
        FlowDecisionNode("Sus-décalage ST présent ?", FigRed)
        FlowTwoBranchRow(
            leftLabel = "OUI (STEMI-like)",
            rightLabel = "NON → Score InterTAK",
            leftContent = { FlowBoxNode("Coronarographie URGENTE d'emblée", "Ne jamais retarder pour un score !", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("InterTAK ≥ 70 : Forte probabilité", "ETT (Ballonisation Apicale circonférentielle dépassant un territoire) + Coro", FigureTone.VIOLET) }
        )
    }
}

@Composable
private fun CmpMyocarditisLakeLouiseFigure() {
    AlgorithmFigureFrame("Critères IRM Lake Louise Révisés 2018 — Myocardite Aiguë", "JACC 2018", FigBlue, minDiagramWidth = 460.dp) {
        FlowBoxNode("Suspicion Clinique (Douleur post-virale, Tropo ↑, Coro Saine)", tone = FigureTone.NAVY)
        FlowDownArrow("2 Critères Principaux Positifs")
        FlowTwoBranchRow(
            leftLabel = "Œdème (T2 / T2-Map ↑)",
            rightLabel = "Lésion (T1 / ECV / LGE non-ischémique)",
            leftColor = FigBlue,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Inflammation Aiguë", "Séquence T2-STIR ou T2 mapping", FigureTone.INFO) },
            rightContent = { FlowBoxNode("Nécrose / Fibrose", "LGE sous-épicardique ou médio-myocardique", FigureTone.ALERT) }
        )
        FlowDownArrow("Résultat")
        FlowBoxNode("LES 2 CRITÈRES (+) → Myocardite Confirmée : Repos Sportif Strict 3-6 mois (Biopsie si forme fulminante)", tone = FigureTone.WARN)
    }
}

@Composable
private fun CardioAcsRiskTimingFigure() {
    AlgorithmFigureFrame("Algorithme ESC ACS 2023 — Délai d'Invasivité (NSTEMI / HEART)", "ESC ACS 2023", FigRed, minDiagramWidth = 500.dp) {
        FlowBoxNode("Douleur Thoracique Sans Sus-décalage ST Persistant", tone = FigureTone.NAVY)
        FlowDownArrow("Cycle Troponine Hs 0h / 1h + Score HEART")
        FlowThreeBranchRow(
            labels = listOf("TRÈS HAUT RISQUE", "HAUT RISQUE (NSTEMI)", "BAS RISQUE (HEART ≤3)"),
            colors = listOf(FigRed, FigAmber, FigGreen),
            contents = listOf(
                { FlowBoxNode("Coro < 2 HEURES", "Choc, Angor réfractaire, TV/FV, IM aiguë", FigureTone.ALERT) },
                { FlowBoxNode("Coro < 24 HEURES", "Tropo H0/H1 ↑ ou Δ ST/T ou GRACE > 140", FigureTone.WARN) },
                { FlowBoxNode("Sortie Précoce", "Rule-out Tropo 0h/1h → Coroscanner/Test", FigureTone.OK) }
            )
        )
    }
}

@Composable
private fun CardioPericarditisFigure() {
    AlgorithmFigureFrame("Diagnostic (≥ 2/4 Critères) & Traitement de la Péricardite", "ESC / ASE Pericardial", FigBlue, minDiagramWidth = 460.dp) {
        FlowBoxNode("≥ 2/4 : Douleur positionnelle • Frottement • SUS-ST diffus / sous-PQ • Épanchement ETT", tone = FigureTone.INFO)
        FlowDownArrow()
        FlowTwoBranchRow(
            leftLabel = "Péricardite Simple",
            rightLabel = "Drapeaux Rouges (Fièvre >38°, Tamponnade, Trauma, ACO)",
            leftColor = FigGreen,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Ambulatoire", "Aspirine/Ibuprofène 1-2 sem + Colchicine 3 mois !", FigureTone.OK) },
            rightContent = { FlowBoxNode("HOSPITALISATION", "Écho urgente + Recherche étiologique (Corticoïdes en 2e intention)", FigureTone.ALERT) }
        )
    }
}

@Composable
private fun CardioPerioperativeRcriFigure() {
    AlgorithmFigureFrame("Évaluation Préopératoire (Score de Lee RCRI — Chirurgie Non Cardiaque)", "ESC NCS 2022", FigBlue, minDiagramWidth = 500.dp) {
        FlowThreeBranchRow(
            labels = listOf("0 Critère (< 1%)", "1-2 Critères (1-7%)", "≥ 3 Critères (> 10%)"),
            colors = listOf(FigGreen, FigAmber, FigRed),
            contents = listOf(
                { FlowBoxNode("Chirurgie Sûre", "Poursuite B-bloquant / Statine si déjà prescrits", FigureTone.OK) },
                { FlowBoxNode("Évaluer Capacité ≥ 4 METs", "ECG + Tropo pré/post-op si risque chirurgical intermédiaire+", FigureTone.WARN) },
                { FlowBoxNode("Concertation Cardio", "Tropo H0-24-48h systématique + ETT / Optimisation", FigureTone.ALERT) }
            )
        )
    }
}

@Composable
private fun NephroAkiCardiorenalFigure() {
    AlgorithmFigureFrame("IRA & Syndrome Cardiorénal — FENa vs FEUrée", "KDIGO / ESC HF", FigTeal, minDiagramWidth = 460.dp) {
        FlowBoxNode("Élévation Créatinine ≥ +26.5 µmol/L ou Oligurie < 0.5 mL/kg/h (6h)", tone = FigureTone.NAVY)
        FlowDownArrow("Différencier Fonctionnelle vs Nécrose Tubulaire (NTA)")
        FlowTwoBranchRow(
            leftLabel = "FENa < 1% (ou FEUrée < 35% si Lasilix)",
            rightLabel = "FENa > 2% (et FEUrée > 50%)",
            leftColor = FigBlue,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("IRA Pré-Rénale / Bas Débit", "Évaluer Congestion Veineuse (VCI ASE) vs Hypovolémie réelle", FigureTone.INFO) },
            rightContent = { FlowBoxNode("Atteinte Organique (NTA)", "Stop Néphrotoxiques (AINS, Aminosides) • Adaptation doses", FigureTone.ALERT) }
        )
    }
}

@Composable
private fun NephroContrastNephropathyFigure() {
    AlgorithmFigureFrame("Prévention Néphropathie aux Produits de Contraste (Score Mehran)", "KDIGO", FigTeal) {
        FlowBoxNode("DFG < 30-45 mL/min ou Mehran ≥ 6 : Hydratation NaCl 0.9% (1 mL/kg/h, 12h avant/après) • Volume PCI < 3×ClCr", tone = FigureTone.INFO)
    }
}

@Composable
private fun NephroAnionGapFigure() {
    AlgorithmFigureFrame("Interprétation Trou Anionique (TA) & Delta-Delta", "Acid-Base", FigTeal) {
        FlowTwoBranchRow(
            leftLabel = "TA Élevé (> 12-16 mmol/L)",
            rightLabel = "TA Normal (Acidose HyperCl-)",
            leftColor = FigRed,
            rightColor = FigAmber,
            leftContent = { FlowBoxNode("MUDPILES", "Lactates (Choc !), Acidocétose, Urémie, Toxiques", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("Pertes HCO₃⁻", "Diarrhées, Acidose Tubulaire Rénale", FigureTone.WARN) }
        )
    }
}

@Composable
private fun NephroDysnatremiaFigure() {
    AlgorithmFigureFrame("Sécurité de Correction des Dysnatrémies", "European Renal", FigTeal) {
        FlowBoxNode("Limite Absolue : NE PAS DÉPASSER ΔNa+ de 8-10 mmol/L par 24 heures !", "Risque de Myélinolyse Centropontine (si Hyponatrémie) ou Œdème Cérébral (si Hypernatrémie)", FigureTone.ALERT)
    }
}

@Composable
private fun PulmoPeDiagnosticAndSpesiFigure() {
    AlgorithmFigureFrame("Algorithme ESC — Diagnostic & Gravité de l'Embolie Pulmonaire", "ESC PE 2019", FigBlue, minDiagramWidth = 480.dp) {
        FlowDecisionNode("Choc / Hypotension (PAS < 90 mmHg) ?", FigRed)
        FlowTwoBranchRow(
            leftLabel = "OUI (Haut Risque)",
            rightLabel = "NON (Normotendu)",
            leftColor = FigRed,
            rightColor = FigBlue,
            leftContent = { FlowBoxNode("ETT Lit Malade → AngioTDM", "Si surcharge VD : Thrombolyse IV + HNF !", FigureTone.ALERT) },
            rightContent = {
                FlowBoxNode("Score Wells + D-Dimères (Seuil Âge×10 si >50a)", "AngioTDM → Si EP (+) → Score sPESI :", FigureTone.INFO)
                FlowDownArrow()
                FlowBoxNode("sPESI = 0 → Ambulatoire possible\nsPESI ≥ 1 + VD (ETT) + Tropo (+) → Surveillance scopée !", tone = FigureTone.WARN)
            }
        )
    }
}

@Composable
private fun PulmoDvtFigure() {
    AlgorithmFigureFrame("Algorithme TVP — Score de Wells & Écho-Doppler Veineux", "ESC VTE", FigBlue) {
        FlowTwoBranchRow(
            leftLabel = "Wells < 2 (Improbable)",
            rightLabel = "Wells ≥ 2 (Probable)",
            leftContent = { FlowBoxNode("D-Dimères en 1ère intention", "Si Négatif → Élimine TVP", FigureTone.OK) },
            rightContent = { FlowBoxNode("Écho-Doppler Compression Direct", "Anticoagulation si positif ou attente longue", FigureTone.WARN) }
        )
    }
}

@Composable
private fun PulmoRespiratoryFailureFigure() {
    AlgorithmFigureFrame("Oxygénothérapie & Détresse Respiratoire (ROX & Berlin SDRA)", "ERS / ICU", FigBlue, minDiagramWidth = 460.dp) {
        FlowBoxNode("PaO₂/FiO₂ : 200-300 (Léger) • 100-200 (Modéré) • < 100 (Sévère)", tone = FigureTone.NAVY)
        FlowDownArrow("Sous Optiflow (NHF) : Indice ROX = (SpO₂/FiO₂) / FR")
        FlowTwoBranchRow(
            leftLabel = "ROX ≥ 4.88 (à H2-H12)",
            rightLabel = "ROX < 2.85 (H2) / < 3.85 (H12)",
            leftColor = FigGreen,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Succès Optiflow", "Poursuivre et surveiller FR", FigureTone.OK) },
            rightContent = { FlowBoxNode("Échec Probable NHF", "Ne pas retarder VNI / Intubation !", FigureTone.ALERT) }
        )
    }
}

@Composable
private fun PulmoVteProphylaxisFigure() {
    AlgorithmFigureFrame("Balance Thrombose (Padoue) vs Hémorragie (IMPROVE)", "CHEST / ASH", FigBlue) {
        FlowTwoBranchRow(
            leftLabel = "Padoue ≥ 4 & IMPROVE < 7",
            rightLabel = "IMPROVE ≥ 7 (Haut Risque Saignement)",
            leftColor = FigGreen,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Prophylaxie Pharmacologique", "Énoxaparine 4000 UI/j ou HNF 5000 UI ×2-3/j", FigureTone.OK) },
            rightContent = { FlowBoxNode("Prophylaxie Mécanique Seule", "Compression pneumatique intermittente", FigureTone.ALERT) }
        )
    }
}

@Composable
private fun PulmoSaosFigure() {
    AlgorithmFigureFrame("Dépistage SAOS en Cardiologie (STOP-BANG)", "ESC AF / HTN", FigBlue) {
        FlowBoxNode("STOP-BANG ≥ 5 (ou 3-4 + IMC>35 / HTA réfractaire / FA récidivante) → Polysomnographie + PPC", tone = FigureTone.INFO)
    }
}

@Composable
private fun ClinicalAuscultationManeuversFigure() {
    AlgorithmFigureFrame("Auscultation Dynamique — Variation des Souffles selon la Précharge", "Sémiologie Cardio", FigViolet, minDiagramWidth = 500.dp) {
        FlowThreeBranchRow(
            labels = listOf("VALSALVA / DEBOUT\n(↓ Retour Veineux)", "ACCROUPISSEMENT\n(↑ Retour + Postch.)", "HANDGRIP / EFFORT\n(↑↑ Postcharge)"),
            colors = listOf(FigViolet, FigBlue, FigAmber),
            contents = listOf(
                { FlowBoxNode("↑ CMH Obstructive\n↑ Prolapsus Mitral", "↓ RAC, IM, IA, RM", FigureTone.VIOLET) },
                { FlowBoxNode("↓ CMH Obstructive\n↓ Prolapsus Mitral", "↑ RAC, IM, IA", FigureTone.INFO) },
                { FlowBoxNode("↑ IM, IA, CIV", "↓ RAC & ↓ CMH Obs.", FigureTone.WARN) }
            )
        )
    }
}

@Composable
private fun ClinicalJvpWaveformFigure() {
    val tealColor = MaterialTheme.colorScheme.secondary
    val baselineColor = MaterialTheme.colorScheme.secondaryContainer
    AlgorithmFigureFrame("Morphologie du Pouls Veineux Jugulaire (Ondes a - c - x - v - y)", "Sémiologie Veineuse", FigTeal) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, tealColor.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    drawLine(baselineColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 1.2.dp.toPx())
                    drawTracePoints(
                        listOf(
                            0.04f to 0.56f, 0.14f to 0.16f,
                            0.20f to 0.48f, 0.25f to 0.36f,
                            0.36f to 0.86f,
                            0.50f to 0.32f,
                            0.60f to 0.74f,
                            0.72f to 0.56f,
                            0.82f to 0.18f,
                            0.90f to 0.50f, 0.96f to 0.82f
                        ),
                        w,
                        h,
                        color = tealColor
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Text("a : Syst. OD", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = adaptiveFigureAccent(FigRed))
                    Text("x : Relax. OD", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = adaptiveFigureAccent(FigBlue))
                    Text("v : Rempl. OD", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = adaptiveFigureAccent(FigViolet))
                    Text("y : Ouv. Tricusp.", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = adaptiveFigureAccent(FigGreen))
                }
                Text(
                    "• Onde a géante/canon : BAV III, TV, HTAP  • x abolie + v géante : IT sévère  • y profonde en W : Constriction",
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ClinicalSyncopeEgsysFigure() {
    AlgorithmFigureFrame("Orientation Syncope — Score EGSYS (ESC Syncope)", "ESC Syncope", FigBlue) {
        FlowTwoBranchRow(
            leftLabel = "EGSYS ≥ 3 pts",
            rightLabel = "EGSYS < 3 pts",
            leftColor = FigRed,
            rightColor = FigGreen,
            leftContent = { FlowBoxNode("Syncope Cardiaque Probable", "Scope + ETT urgente + Exclure BAV / TV / RAC / EP", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("Origine Réflexe / Orthostatique", "Test d'hypotension orthostatique + Éducation", FigureTone.OK) }
        )
    }
}

@Composable
private fun PseDiureticNatriuresisFigure() {
    AlgorithmFigureFrame("Algorithme ESC Décongestion — Natriurèse & Résistance aux Diurétiques", "ESC HF 2021/23", FigTeal, minDiagramWidth = 460.dp) {
        FlowBoxNode("Bolus Furosémide IV (1-2× dose orale ou 40-80 mg si naïf)", tone = FigureTone.NAVY)
        FlowDownArrow("Évaluation Précoce H2 (Na+ Urinaire) & H6 (Diurèse)")
        FlowDecisionNode("UNa+ < 50-70 mmol/L (à H2) OU Diurèse < 100-150 mL/h (à H6) ?", FigTeal)
        FlowTwoBranchRow(
            leftLabel = "OUI (Réponse Insuffisante)",
            rightLabel = "NON (Bonne Réponse)",
            leftColor = FigRed,
            rightColor = FigGreen,
            leftContent = { FlowBoxNode("DOUBLER Furosémide IV / PSE", "Si tjrs réfractaire : Blocage Séquentiel (+ Thiazide Hctz / Acétazolamide / SGLT2i)", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("Maintenir Doses Efficaces", "Répéter / 12h + Surveiller Créat & K+ 1×/j", FigureTone.OK) }
        )
    }
}

@Composable
private fun PseShockEscalationFigure() {
    AlgorithmFigureFrame("Escalade Amines Vasoactives en Choc Cardiogénique", "ESC Shock", FigRed, minDiagramWidth = 460.dp) {
        FlowBoxNode("PAM < 65 mmHg + Signes d'Hypoperfusion (Lactates > 2, Marbrures, Oligurie)", tone = FigureTone.NAVY)
        FlowDownArrow("Titration Dynamique")
        FlowTwoBranchRow(
            leftLabel = "Bas Débit Dominé (IC < 2.2)",
            rightLabel = "Vasoplégie / PAM < 65 Persistante",
            leftColor = FigBlue,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Dobutamine (2.5-15 µg/kg/min)", "Ou Lévosimendan si B-bloqué chronique", FigureTone.INFO) },
            rightContent = { FlowBoxNode("Noradrénaline (0.05-1+ µg/kg/min)", "Cible PAM 65 mmHg • Assistance (Impella/ECMO) si réfractaire", FigureTone.ALERT) }
        )
    }
}

@Composable
private fun PseFibrinolysisFigure() {
    AlgorithmFigureFrame("Stratégie de Reperfusion STEMI — ICP Primaire vs Fibrinolyse", "ESC STEMI / ACS", FigRed, minDiagramWidth = 460.dp) {
        FlowBoxNode("Diagnostic STEMI (Douleur < 12h + Sus-décalage ST)", tone = FigureTone.NAVY)
        FlowDownArrow()
        FlowDecisionNode("Délai Premier Contact Médical → Passage du Guide KT ≤ 120 min ?")
        FlowTwoBranchRow(
            leftLabel = "OUI (≤ 120 min)",
            rightLabel = "NON (> 120 min)",
            leftColor = FigGreen,
            rightColor = FigRed,
            leftContent = { FlowBoxNode("Angioplastie Primaire (ICP)", "Cible transfert direct ≤ 60-90 min", FigureTone.OK) },
            rightContent = { FlowBoxNode("Fibrinolyse IV (< 10 min) + HNF/Énox + DAPT", "Évaluation à 60-90 min :\n• Résolution ST < 50% → Angioplastie SAUVETAGE immédiate\n• Succès → Coro systématique 2-24h", FigureTone.ALERT) }
        )
    }
}

@Composable
private fun CardioElectricalEmergencyFigure() {
    AlgorithmFigureFrame("Urgences Rythmiques Graves (Orage Rythmique / BAV Complet)", "ESC VA / Brady", FigRed, minDiagramWidth = 460.dp) {
        FlowTwoBranchRow(
            leftLabel = "Orage Rythmique (≥ 3 chocs/TV 24h)",
            rightLabel = "BAV / Torsades sur Bradycardie",
            leftColor = FigRed,
            rightColor = FigAmber,
            leftContent = { FlowBoxNode("Amiodarone IV + Propranolol / Esmolol", "Correction K+/Mg²+ + Sédation + Revascularisation/Ablation", FigureTone.ALERT) },
            rightContent = { FlowBoxNode("Isoprénaline PSE (FC cible 90-100) ou SEES", "Arrêt drogues bradycardisantes + Sulfate Mg 2g IV si Torsades", FigureTone.WARN) }
        )
    }
}

@Composable
private fun EcgLqtsTypesAndSchwartzFigure() {
    AlgorithmFigureFrame(
        "Syndrome du QT Long (LQTS) — Morphologies LQT1 / LQT2 / LQT3 & Schwartz",
        "Schwartz 2011 & ESC 2022 SCD",
        FigViolet,
        minDiagramWidth = 560.dp
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "LQT1 (KCNQ1 • IKs)",
                subtitle = "Onde T à BASE LARGE précoce\nGâchette : Effort / NAGE → Nadolol",
                accent = FigBlue,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.12f to 0.58f, 0.16f to 0.51f, 0.21f to 0.58f,
                        0.26f to 0.58f, 0.30f to 0.20f, 0.34f to 0.62f, 0.38f to 0.58f,
                        0.50f to 0.36f, 0.64f to 0.24f, 0.78f to 0.38f, 0.88f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "LQT2 (KCNH2 • IKr)",
                subtitle = "Onde T PLATE BIFIDE / crochetée\nGâchette : Bruits / Post-partum",
                accent = FigAmber,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.12f to 0.58f, 0.16f to 0.51f, 0.21f to 0.58f,
                        0.26f to 0.58f, 0.30f to 0.20f, 0.34f to 0.62f, 0.42f to 0.58f,
                        0.52f to 0.43f, 0.59f to 0.51f, 0.68f to 0.40f, 0.84f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "LQT3 (SCN5A • INa)",
                subtitle = "Long ST PLAT + T tardive pointue\nGâchette : SOMMEIL → Méxilétine",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.12f to 0.58f, 0.16f to 0.51f, 0.21f to 0.58f,
                        0.26f to 0.58f, 0.30f to 0.20f, 0.34f to 0.62f, 0.64f to 0.58f,
                        0.73f to 0.22f, 0.83f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
        }
        FlowDownArrow("Score Diagnostique de Schwartz (QTc + TdP/Syncope + Notched T/TWA + Famille)")
        FlowThreeBranchRow(
            labels = listOf("≤ 1,0 pt", "1,5 – 3,0 pts", "≥ 3,5 pts (Diagnostic)"),
            colors = listOf(FigGreen, FigAmber, FigRed),
            contents = listOf(
                { FlowBoxNode("Faible Probabilité", "Éliminer cause acquise / hypokaliémie", FigureTone.OK) },
                { FlowBoxNode("Intermédiaire", "Test effort (QTc 4e min ≥480) + Holter + Génétique", FigureTone.WARN) },
                { FlowBoxNode("LQTS Confirmé", "Nadolol 1re ligne (+ Méxilétine si LQT3) + CredibleMeds.org", FigureTone.ALERT) }
            )
        )
    }
}

@Composable
private fun EcgRvhFigure() {
    AlgorithmFigureFrame(
        "Hypertrophie Ventriculaire Droite (HVD / RVH) & Différentiels Grande Onde R en V1",
        "AHA/ACCF/HRS ECG Chamber Recommendations",
        FigBlue,
        minDiagramWidth = 540.dp
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "V1 (HVD Typique + Strain VD)",
                subtitle = "R ≥ 7 mm, R/S > 1 (ou qR) + ST↓ & T(-)",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.14f to 0.58f, 0.19f to 0.44f, 0.24f to 0.58f,
                        0.32f to 0.58f, 0.35f to 0.65f, 0.40f to 0.14f, 0.46f to 0.62f,
                        0.56f to 0.68f, 0.68f to 0.78f, 0.80f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "V5 / V6 (HVD Latérale)",
                subtitle = "Onde S profonde > R (R/S < 1)\nSokolow VD : RV1 + SV5/6 ≥ 10.5 mm",
                accent = FigBlue,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.14f to 0.58f, 0.19f to 0.50f, 0.24f to 0.58f,
                        0.32f to 0.58f, 0.37f to 0.42f, 0.44f to 0.88f, 0.52f to 0.58f,
                        0.66f to 0.48f, 0.80f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
        }
        FlowDownArrow("6 Diagnostics Différentiels d'une Grande Onde R en V1")
        FlowBoxNode(
            "1. HVD (Axe ≥ +110°, HTAP)  •  2. IDM Postérieur (V7–V9)  •  3. Bloc Branche Droit\n4. WPW Type A (onde delta +)  •  5. CMH Septale  •  6. Inversion V1–V2 / Sujet Jeune",
            tone = FigureTone.INFO
        )
    }
}

@Composable
private fun EcgSvtAndFlutterFigure() {
    AlgorithmFigureFrame(
        "Tachycardies Régulières à QRS Fins (RP vs PR) & Flutter Atrial 2:1",
        "2019 ESC SVT Guidelines",
        FigBlue,
        minDiagramWidth = 560.dp
    ) {
        FlowBoxNode("Tachycardie à QRS Fins (< 120 ms) — Analyser Régularité & Ondes P/F", tone = FigureTone.NAVY)
        FlowDownArrow("Mesurer l'intervalle RP par rapport à PR")
        FlowThreeBranchRow(
            labels = listOf("RP < 70 ms (Invisible)", "70 ms ≤ RP < PR", "RP > PR"),
            colors = listOf(FigBlue, FigViolet, FigAmber),
            contents = listOf(
                { FlowBoxNode("TRIN Typique", "Pseudo-r' V1, pseudo-S inf.", FigureTone.INFO) },
                { FlowBoxNode("TRVA (WPW Orthodr.)", "P' négative juste post-QRS", FigureTone.VIOLET) },
                { FlowBoxNode("Tachycardie Atriale", "Ou PJRT / TRIN Fast-Slow", FigureTone.WARN) }
            )
        )
        FlowDownArrow("Si Aspect en Dents de Scie ~300/min en DII–DIII–aVF")
        EcgPaperWaveformCard(
            title = "Flutter Atrial Typique Anti-Horaire (Conduction 2:1 ≈ 150 bpm)",
            subtitle = "Ondes F négatives continues 'en toit d'usine' sans retour isoélectrique → ATTENTION aux 2:1 masqués !",
            accent = FigRed
        ) { w, h, _ ->
            drawTracePoints(
                listOf(
                    0.02f to 0.52f, 0.12f to 0.68f, 0.15f to 0.42f, 0.26f to 0.72f,
                    0.29f to 0.14f, 0.32f to 0.72f, 0.44f to 0.74f, 0.47f to 0.45f,
                    0.58f to 0.72f, 0.61f to 0.14f, 0.64f to 0.72f, 0.76f to 0.74f,
                    0.79f to 0.45f, 0.92f to 0.72f, 0.96f to 0.48f
                ), w, h
            )
        }
    }
}

@Composable
private fun EcgPericarditisVsErVsStemiFigure() {
    AlgorithmFigureFrame(
        "Diagnostic Différentiel du Sus-Décalage ST : Péricardite vs Repol. Précoce vs STEMI",
        "ESC Pericardial & STEMI Guidelines",
        FigRed,
        minDiagramWidth = 560.dp
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "Péricardite Aiguë",
                subtitle = "ST CONCAVE diffus + PR↓\nSigne Spodick (TP↓) + ST/T ≥ 0.25",
                accent = FigBlue,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.12f to 0.58f, 0.17f to 0.50f, 0.23f to 0.66f,
                        0.28f to 0.66f, 0.33f to 0.18f, 0.38f to 0.58f, 0.46f to 0.45f,
                        0.60f to 0.42f, 0.72f to 0.25f, 0.84f to 0.54f, 0.96f to 0.62f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Repolarisation Précoce",
                subtitle = "Encoche J ('Fish-hook') V4\nST/T V6 < 0.25 • Pas de PR↓",
                accent = FigGreen,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.12f to 0.58f, 0.17f to 0.50f, 0.22f to 0.58f,
                        0.28f to 0.58f, 0.33f to 0.16f, 0.38f to 0.64f, 0.42f to 0.42f,
                        0.45f to 0.48f, 0.58f to 0.40f, 0.72f to 0.18f, 0.84f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "STEMI / OCA (Urgence)",
                subtitle = "ST CONVEXE systématisé\n+ SOUS-DÉCALAGE EN MIROIR",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawTracePoints(
                    listOf(
                        0.04f to 0.58f, 0.12f to 0.58f, 0.17f to 0.50f, 0.22f to 0.58f,
                        0.28f to 0.58f, 0.33f to 0.18f, 0.38f to 0.32f, 0.52f to 0.24f,
                        0.68f to 0.32f, 0.82f to 0.58f, 0.96f to 0.58f
                    ), w, h
                )
            }
        }
    }
}

@Composable
private fun EcgPacemakerMalfunctionFigure() {
    AlgorithmFigureFrame(
        "Dysfonctionnements de Pacemaker — Capture, Écoute & Règle de l'Aimant",
        "ESC 2021 Cardiac Pacing Guidelines",
        FigNavy,
        minDiagramWidth = 560.dp
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EcgPaperWaveformCard(
                title = "Capture Normale",
                subtitle = "Spike net suivi d'un QRS large BBG-like",
                accent = FigGreen,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawLine(FigBlue, Offset(w * 0.26f, h * 0.18f), Offset(w * 0.26f, h * 0.76f), strokeWidth = 2.dp.toPx())
                drawTracePoints(
                    listOf(
                        0.05f to 0.58f, 0.26f to 0.58f, 0.31f to 0.78f, 0.42f to 0.22f,
                        0.52f to 0.58f, 0.68f to 0.46f, 0.84f to 0.58f, 0.95f to 0.58f
                    ), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Défaut de Capture",
                subtitle = "Spike présent SANS QRS → Écarter HyperK+, IDM, déplacement sonde",
                accent = FigRed,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawLine(FigRed, Offset(w * 0.28f, h * 0.14f), Offset(w * 0.28f, h * 0.80f), strokeWidth = 2.4.dp.toPx())
                drawLine(FigRed, Offset(w * 0.68f, h * 0.14f), Offset(w * 0.68f, h * 0.80f), strokeWidth = 2.4.dp.toPx())
                drawTracePoints(
                    listOf(0.05f to 0.58f, 0.95f to 0.58f), w, h
                )
            }
            EcgPaperWaveformCard(
                title = "Sous-Détection (Undersensing)",
                subtitle = "Spike intempestif SUR onde T spontanée (risque R/T → FV)",
                accent = FigAmber,
                modifier = Modifier.weight(1f)
            ) { w, h, _ ->
                drawLine(FigRed, Offset(w * 0.58f, h * 0.14f), Offset(w * 0.58f, h * 0.78f), strokeWidth = 2.2.dp.toPx())
                drawTracePoints(
                    listOf(
                        0.05f to 0.58f, 0.18f to 0.58f, 0.23f to 0.18f, 0.28f to 0.64f,
                        0.34f to 0.58f, 0.48f to 0.44f, 0.58f to 0.44f, 0.63f to 0.80f,
                        0.72f to 0.58f, 0.95f to 0.58f
                    ), w, h
                )
            }
        }
        FlowDownArrow("Réflexe d'Urgence devant Sur-Écoute (Pauses) ou TRP")
        FlowBoxNode("Poser un AIMANT → Passe en mode ASYNCHRONE (VOO/DOO) : stoppe immédiatement la Sur-Écoute & la TRP ! Si Défaut Capture → Ionogramme (HyperK+) + Rx Thorax", tone = FigureTone.ALERT)
    }
}

@Composable
private fun CmpArvcTaskForceFigure() {
    AlgorithmFigureFrame(
        "Critères Révisés 2010 ARVC Task Force (6 Catégories) & Tracés Typiques V1–V3",
        "Marcus FI et al. Circulation 2010 • ESC CMP 2023",
        FigRed,
        minDiagramWidth = 580.dp
    ) {
        // Matrice des 6 catégories
        FigureMatrixRow(
            cells = listOf("Catégorie", "Critère MAJEUR (M)", "Critère MINEUR (m)"),
            bgColors = listOf(FigNavy, FigRed, FigAmber),
            textColors = listOf(Color.White, Color.White, Color.White),
            isHeader = true
        )
        FigureMatrixRow(
            cells = listOf(
                "I. Écho / IRM\n(+ Akinésie VD)",
                "PLAX ≥32mm (≥19/m²) • PSAX ≥36mm (≥21/m²) • FAC ≤33% • IRM VTDVD ≥110(H)/100(F) ou FEVD ≤40%",
                "PLAX 29-31mm (≥16/m²) • PSAX 32-35mm (≥18/m²) • FAC 34-40% • IRM VTDVD ≥100(H)/90(F) ou FEVD 41-45%"
            ),
            bgColors = listOf(Color(0xFFF8FAFC), Color(0xFFFEF2F2), Color(0xFFFFFBEB))
        )
        FigureMatrixRow(
            cells = listOf(
                "II. Biopsie\nIII. Repol ECG\nIV. Dépol ECG",
                "• Myocytes < 60% + fibrose\n• T(-) V1-V3 (>14 ans sans BBD)\n• ONDE EPSILON V1-V3",
                "• Myocytes 60-75% + fibrose\n• T(-) V1-V2 ou V4-V6 (ou V1-V4 si BBD)\n• TAD ≥ 55 ms V1-V3 ou SAECG +"
            ),
            bgColors = listOf(Color(0xFFF8FAFC), Color(0xFFFEF2F2), Color(0xFFFFFBEB))
        )
        FigureMatrixRow(
            cells = listOf(
                "V. Arythmie\nVI. Famille",
                "• TV BBG axe SUPÉRIEUR\n• 1er deg ARVC ou Gène + (PKP2/DSP)",
                "• TV BBG axe INF ou > 500 ESV/24h\n• MS < 35 ans / 2e deg ARVC"
            ),
            bgColors = listOf(Color(0xFFF8FAFC), Color(0xFFFEF2F2), Color(0xFFFFFBEB))
        )

        EcgPaperWaveformCard(
            title = "Signature ECG ARVC en V1–V3 : Onde Epsilon + Ondes T Négatives",
            subtitle = "Onde Epsilon (flèche fin de QRS) + TAD ≥ 55 ms + Ondes T(-) V1-V3 (>14 ans, sans BBD)",
            accent = FigRed
        ) { w, h, _ ->
            // Fleche pointant l'onde Epsilon
            drawArrowVertical(w * 0.44f, h * 0.16f, h * 0.44f, FigRed)
            drawTracePoints(
                listOf(
                    0.04f to 0.58f, 0.14f to 0.58f, 0.19f to 0.51f, 0.24f to 0.58f,
                    0.31f to 0.58f, 0.35f to 0.30f, 0.39f to 0.78f,
                    0.42f to 0.52f, 0.44f to 0.46f, 0.47f to 0.58f, // Onde Epsilon!
                    0.58f to 0.66f, 0.68f to 0.78f, 0.78f to 0.58f, 0.96f to 0.58f
                ), w, h
            )
        }
        FlowBoxNode(
            "Certaine (Definite) = ≥ 2M OU 1M+2m OU ≥ 4m (cat. distinctes) • Borderline = 1M+1m / 3m • Arrêt STRICT Sport + BB + ARVC Risk (DAI)",
            tone = FigureTone.ALERT
        )
    }
}
