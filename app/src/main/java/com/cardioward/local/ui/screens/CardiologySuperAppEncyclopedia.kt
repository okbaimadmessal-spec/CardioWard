package com.cardioward.local.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.ui.theme.CardioTheme
import java.util.Locale

data class CardiologyEncyclopediaEntry(
    val physiopathologyAndRationale: String,
    val diagnosticAndThresholdPearls: List<String>,
    val practicalManagementSteps: List<String>,
    val bibliographicReferences: List<String>
)

object CardiologySuperAppEncyclopedia {

    fun lookupClinicalReference(badge: String, title: String): CardiologyEncyclopediaEntry {
        val key = "$badge $title".lowercase(Locale.FRANCE)
        return when {
            key.contains("sgarbossa") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Dans le bloc de branche gauche (BBG) ou le rythme électro-entraîné ventriculaire droit, la dépolarisation anormale entraîne une discordance appropriée de la repolarisation (ST/T opposés au QRS). Une concordance du segment ST ou une discordance excessive (ratio ST/S ≤ -0.25) traduit une lésion transmurale aiguë par occlusion coronaire aiguë (OCA).",
                diagnosticAndThresholdPearls = listOf(
                    "Sus-décalage ST concordant ≥ 1 mm dans au moins 1 dérivation (5 points) : Spécificité > 98% pour une occlusion coronaire aiguë.",
                    "Sous-décalage ST concordant ≥ 1 mm en V1, V2 ou V3 (3 points) : Traduit une lésion transmurale postéro-basale (équivalent ST+ postérieur).",
                    "Critère de Smith modifié : Ratio ST / onde S ≤ -0.25 dans toute dérivation avec ≥ 1 mm de sus-décalage discordant (Sensibilité 91%, Spécificité 90%).",
                    "Signe de Cabrera : Crochetage (notching) de ≥ 40 ms sur la branche ascendante de l'onde S en V3-V4."
                ),
                practicalManagementSteps = listOf(
                    "Si ≥ 1 critère de Smith/Sgarbossa est positif chez un patient symptomatique : activation immédiate de la salle de cathétérisme (stratégie STEMI < 60-90 min).",
                    "Ne pas attendre le dosage de la troponine pour décider de la reperfusion en présence d'une concordance ST.",
                    "Réaliser une ETT au lit en cas de doute (recherche d'une akinésie septo-antérieure distincte du mouvement septal paradoxal de BBG)."
                ),
                bibliographicReferences = listOf(
                    "Sgarbossa EB et al. Electrocardiographic diagnosis of evolving acute myocardial infarction in the presence of left bundle-branch block. N Engl J Med. 1996;334:481-487.",
                    "Smith SW et al. Diagnosis of ST-elevation myocardial infarction in the presence of left bundle branch block with the ST-elevation to S-wave ratio in a modified Sgarbossa rule. Ann Emerg Med. 2012;60:766-776.",
                    "Byrne RA et al. 2023 ESC Guidelines for the management of acute coronary syndromes. Eur Heart J. 2023;44:3720-3826."
                )
            )

            key.contains("brugada") || key.contains("vereckei") || key.contains("qrs larges") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Toute tachycardie régulière à QRS larges (≥ 120 ms) est une Tachycardie Ventriculaire (TV) jusqu'à preuve du contraire (80% dans la population générale, > 90% en présence d'un antécédent d'infarctus ou de cardiomyopathie). En TV, l'activation débute dans le myocarde ventriculaire de travail (conduction cellule à cellule lente durant les 40 premières millisecondes), contrairement aux TSV aberrantes qui empruntent le réseau His-Purkinje rapide au début du QRS.",
                diagnosticAndThresholdPearls = listOf(
                    "Dissociation auriculo-ventriculaire (activité atriale plus lente et indépendante des QRS, complexes de capture ou de fusion de Dressler) : Spécificité 100% pour une TV.",
                    "Absence de complexe RS de V1 à V6 (concordance positive ou négative précordiale) : Spécificité 100% pour une TV.",
                    "Intervalle début R → nadir S > 100 ms dans une dérivation précordiale (Signe de Brugada).",
                    "Critère d'aVR de Vereckei : Onde R initiale dominante en aVR ou Vi/Vt ≤ 1 (vitesse initiale sur 40 ms inférieure à la vitesse terminale).",
                    "Critère de Pava : Temps de pic de l'onde R (RWPT) ≥ 50 ms en DII."
                ),
                practicalManagementSteps = listOf(
                    " ⚠️ PIÈGE FATAL : Ne JAMAIS administrer de Vérapamil ou de Diltiazem IV devant une tachycardie à QRS larges (risque de collapsus hémodynamique et dégénérescence en FV).",
                    "Si instabilité hémodynamique (choc, OAP, angor, trouble de conscience) : Choc électrique externe (CEE) synchronisé immédiat (150-200 J biphasique) sous sédation courte.",
                    "Si TV bien tolérée : Amiodarone IV (300 mg sur 20-30 min dans G5%) ou Procaïnamide IV (10 mg/kg) ou CEE programmé."
                ),
                bibliographicReferences = listOf(
                    "Brugada P et al. A new approach to the differential diagnosis of a regular tachycardia with a wide QRS complex. Circulation. 1991;83:1649-1659.",
                    "Vereckei A et al. New algorithm using only lead aVR for differential diagnosis of wide QRS complex tachycardia. Heart Rhythm. 2008;5:89-98.",
                    "Zeppenfeld K et al. 2022 ESC Guidelines for the management of patients with ventricular arrhythmias and the prevention of sudden cardiac death. Eur Heart J. 2022;43:3997-4126."
                )
            )

            key.contains("lqts") || key.contains("lqt1") || key.contains("syndrome du qt long") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Les Syndromes du QT Long Congénitaux (LQTS) sont des canalopathies héréditaires altérant la phase 3 de repolarisation ventriculaire : perte de fonction des canaux potassiques IKs (LQT1 : KCNQ1) ou IKr (LQT2 : KCNH2/hERG), ou gain de fonction du courant sodique tardif INa (LQT3 : SCN5A). Ce retard de repolarisation génère des post-dépolarisations précoces déclenchant des Torsades de Pointes polymorphes.",
                diagnosticAndThresholdPearls = listOf(
                    "Score Diagnostique de Schwartz (1993/2011) : ≥ 3.5 pts = LQTS certain ; 1.5–3.0 pts = probabilité intermédiaire ; ≤ 1.0 pt = faible probabilité. Inclut le QTc à la 4e min de récupération post-effort ≥ 480 ms (+1 pt).",
                    "LQT1 (KCNQ1, ~45%) : Onde T à base large ; syncopes déclenchées à l'effort et surtout la NAGE / immersion en eau froide.",
                    "LQT2 (KCNH2/hERG, ~40%) : Onde T plate, peu ample, bifide/crochetée ; déclenchée par bruits soudains (réveil, téléphone) et période POST-PARTUM ; très sensible à l'hypokaliémie.",
                    "LQT3 (SCN5A, ~10%) : Long segment ST isoélectrique plat + onde T tardive étroite et pointue ; survient au SOMMEIL / bradycardie nocturne (le QT se raccourcit à l'effort)."
                ),
                practicalManagementSteps = listOf(
                    "Bêta-bloquant non sélectif en 1re ligne (NADOLOL ou Propranolol, Classe I ESC 2022) chez tous les patients diagnostiqués (même QTc normal porteurs génotypiques).",
                    "LQT3 : Associer la MÉXILÉTINE (bloqueur du canal INa tardif) qui raccourcit directement le QTc.",
                    "Corriger impérativement K+ (4.5–5.0 mmol/L) et Mg2+ (MgSO4 2 g IV si TdP) et proscrire à vie les médicaments listés sur CredibleMeds.org."
                ),
                bibliographicReferences = listOf(
                    "Schwartz PJ, Crotti L. QTc behavior during exercise and genetic testing for the long-QT syndrome. Circulation. 2011;124:2181-2184.",
                    "Zeppenfeld K et al. 2022 ESC Guidelines for ventricular arrhythmias and prevention of sudden cardiac death. Eur Heart J. 2022;43:3997-4126."
                )
            )

            key.contains("hvd") || key.contains("rvh") || key.contains("ventriculaire droite") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Normalement dominée par les forces électriques du ventricule gauche, la dépolarisation ventriculaire ne dévie vers la droite et en avant qu'en cas d'augmentation importante de la masse myocardique du VD (HTAP sévère, cœur pulmonaire chronique, sténose pulmonaire, tétralogie de Fallot, CIA).",
                diagnosticAndThresholdPearls = listOf(
                    "Indice de Sokolow-Lyon HVD : R(V1) + S(V5 ou V6) ≥ 10.5 mm (spécificité ~95%).",
                    "Critères V1 spécifiques (AHA/ACCF/HRS) : Ratio R/S en V1 > 1.0, onde R en V1 ≥ 7 mm, onde S en V1 < 2 mm, aspect qR en V1, déviation axiale droite ≥ +110°, surcharge VD (ST↓ + T- en V1-V3).",
                    "Diagnostics différentiels impératifs d'une grande onde R en V1 : Infarctus postéro-basal (V7-V9), Bloc de Branche Droit, WPW Type A, CMH septale, dextrocardie / inversion d'électrodes."
                ),
                practicalManagementSteps = listOf(
                    "Enregistrer systématiquement les dérivations postérieures (V7-V9) si contexte angineux pour éliminer un IDM postérieur.",
                    "Confirmer à l'ETT (épaisseur paroi libre VD > 5 mm, PAPs, TAPSE, septum paradoxal en D) et rechercher une cardiopathie congénitale ou HTAP."
                ),
                bibliographicReferences = listOf(
                    "Hancock EW et al. AHA/ACCF/HRS Recommendations for the Standardization and Interpretation of the Electrocardiogram: Part V (Chamber Enlargement). J Am Coll Cardiol. 2009;53:992-1002.",
                    "Humbert M et al. 2022 ESC/ERS Guidelines for the diagnosis and treatment of pulmonary hypertension. Eur Heart J. 2022;43:3618-3731."
                )
            )

            key.contains("tsv") || key.contains("flutter") || key.contains("qrs fins") || key.contains("ashman") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Les tachycardies supraventriculaires (TSV) régulières à QRS fins (< 120 ms) sont classées selon la relation temporelle entre l'onde P rétrograde et le QRS (intervalle RP vs PR) : réentrée intranodale (TRIN), réentrée sur voie accessoire orthodromique (TRVA/WPW) ou foyer atrial (TA). Le flutter atrial typique anti-horaire utilise l'isthme cavo-tricuspide à ~300/min.",
                diagnosticAndThresholdPearls = listOf(
                    "RP < 70 ms (onde P masquée dans le QRS ou pseudo-r' en V1 / pseudo-S en DII-DIII-aVF) : TRIN Typique (Slow-Fast, ~60% des TSV).",
                    "70 ms ≤ RP < PR : TRVA orthodromique sur voie accessoire (WPW caché ou patent) ou TRIN atypique.",
                    "RP > PR : Tachycardie Atriale focale, PJRT de Coumel ou TRIN Fast-Slow.",
                    "Flutter typique 2:1 : Tachycardie régulière à ~150 bpm avec ondes F en dents de scie sans ligne isoélectrique, négatives en DII-DIII-aVF et positives en V1."
                ),
                practicalManagementSteps = listOf(
                    "Instabilité hémodynamique → Cardioversion électrique synchronisée immédiate.",
                    "TSV régulière tolérée → Manœuvre de Valsalva Modifiée (REVERT) puis Adénosine IVD flash (6 mg puis 12 mg) — contre-indiquée si asthme sévère ou FA pré-excitée.",
                    "Ne JAMAIS prescrire un bloqueur sodique (Flécaïnide) sans freinateur nodal (Bêta-bloquant) dans le flutter atrial au risque de passer en conduction 1:1 à 300/min."
                ),
                bibliographicReferences = listOf(
                    "Brugada J et al. 2019 ESC Guidelines for the management of patients with supraventricular tachycardia. Eur Heart J. 2020;41:655-720."
                )
            )

            (key.contains("repol") && key.contains("péricardite")) || key.contains("spodick") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'inflammation péricardique diffuse irrite le sous-épicarde (courant de lésion sous-épicardique atrial et ventriculaire) sans nécrose transmurale coronarienne, d'où une élévation ST concave diffuse non systématisée avec sous-décalage PQ, contrairement au STEMI (territoire artériel + image en miroir) et à la repolarisation précoce physiologique.",
                diagnosticAndThresholdPearls = listOf(
                    "Péricardite aiguë : Sous-décalage PQ (PR) diffus + Sus-décalage PR / sous-décalage ST en aVR + Signe de Spodick (segment TP descendant) + Ratio ST/T en V6 ≥ 0.25.",
                    "Repolarisation précoce : Sujet jeune/sportif, encoche ou Empâtement ('Fish-hook') au point J en V4, ondes T amples asymétriques, absence de PR↓ et Ratio ST/T V6 < 0.25.",
                    "Tout sous-décalage ST en miroir (hors aVR/V1), tout ST convexe ou apparition d'onde Q doit faire suspecter un STEMI jusqu'à preuve coronarographique."
                ),
                practicalManagementSteps = listOf(
                    "Toujours doser Troponine hs (myopéricardite si positive) et réaliser une ETT (recherche épanchement péricardique).",
                    "Traitement 1re ligne ESC péricardite : Aspirine/AINS + Colchicine 0.5 mg (×1 ou ×2/j selon poids ≥ 70 kg) pendant 3 mois + restriction d'effort sportif ≥ 3 mois."
                ),
                bibliographicReferences = listOf(
                    "Adler Y et al. 2015 ESC Guidelines for the diagnosis and management of pericardial diseases. Eur Heart J. 2015;36:2921-2964.",
                    "Spodick DH. Diagnostic electrocardiographic sequences in acute pericarditis. Significance of PR segment and PR vector changes. Circulation. 1973;48:575-580."
                )
            )

            key.contains("pacemaker") || key.contains("ecg #19") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'analyse d'un ECG de stimulateur cardiaque repose sur la détection des spikes de stimulation et l'évaluation de deux fonctions distinctes : l'ENTRAÎNEMENT/CAPTURE (un spike dépolarise-t-il efficacement l'oreillette ou le ventricule ?) et l'ÉCOUTE/DÉTECTION (le boîtier reconnaît-il correctement l'activité intrinsèque sans pause ni stimulation compétitive ?).",
                diagnosticAndThresholdPearls = listOf(
                    "Défaut de capture : Spike sans QRS/P qui suit — urgences métaboliques à écarter en priorité : Hyperkaliémie sévère, ischémie/IDM à l'apex VD, antiarythmiques Ic, déplacement ou rupture de sonde.",
                    "Sous-détection (Undersensing) : Le boîtier ignore les QRS spontanés et délivre des spikes asynchrones (risque R sur T / FV).",
                    "Sur-écoute (Oversensing) : Le PM détecte à tort des myopotentiels, interférences ou ondes T → inhibition inappropriée et pauses longues/asystolie.",
                    "TRP (Tachycardie par Réentrée Électronique) : Stimulation ventriculaire à la fréquence maximale entretenue par une conduction rétrograde V→A."
                ),
                practicalManagementSteps = listOf(
                    "L'application d'un AIMANT sur le boîtier force le mode asynchrone (VOO / DOO) : confirme/teste la capture, supprime immédiatement une sur-écoute et interrompt une TRP !",
                    "Devant un défaut de capture : ionogramme (Gluconate de Calcium si hyperK+), Rx Thorax face/profil (position sonde), avis rythmologique pour reprogrammation."
                ),
                bibliographicReferences = listOf(
                    "Glikson M et al. 2021 ESC Guidelines on cardiac pacing and cardiac resynchronization therapy. Eur Heart J. 2021;42:3427-3520."
                )
            )

            key.contains("qtc") || key.contains("tisdale") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'allongement de l'intervalle QTc traduit un retard de repolarisation ventriculaire (dysfonction des canaux potassiques IKr/IKs ou persistance du courant sodique INa tardif), favorisant les post-dépolarisations précoces (EAD) et le déclenchement de Torsades de Pointes (TdP) dégénérant en fibrillation ventriculaire.",
                diagnosticAndThresholdPearls = listOf(
                    "Formule de Fridericia (QT / RR^(1/3)) ou Framingham : nettement plus fiable que Bazett lorsque la FC est < 60 bpm ou > 90 bpm (Bazett surestime le QTc en tachycardie).",
                    "En cas de QRS larges (BBG ou stimulation ventriculaire ≥ 120 ms) : utiliser le QTc corrigé de Bogossian (QTmesuré - 48.5% de la durée du QRS) ou JT corrigé.",
                    "Seuil d'alerte critique : QTc ≥ 500 ms (ou augmentation > 60 ms sous traitement) = risque élevé imminent de Torsades de Pointes.",
                    "Mesurer le QT en DII ou V5 par la méthode de la tangente sur la pente descendante maximale de l'onde T (en excluant l'onde U)."
                ),
                practicalManagementSteps = listOf(
                    "Arrêt immédiat de tout médicament allongeant le QT (cordarone, sotalol, macrolides, fluoroquinolones, neuroleptiques, ondansétron).",
                    "Correction électrolytique agressive : Sulfate de Magnésium 2 g IVL en 10 min (même si magnésémie normale) + Recharge potassique pour cible K+ entre 4.5 et 5.0 mmol/L.",
                    "En cas de Torsades de Pointes récidivantes bradycardie-dépendantes : Isoprénaline IVSE ou sonde d'entraînement électrosystolique (overdrive pacing à 90-100 bpm)."
                ),
                bibliographicReferences = listOf(
                    "Schwartz PJ, Crotti L. QTc behavior during exercise and genetic testing for the long-QT syndrome. Circulation. 2011;124:2181-2184.",
                    "Rautaharju PM et al. AHA/ACCF/HRS recommendations for the standardization and interpretation of the electrocardiogram: Part IV: the ST segment, T and U waves, and the QT interval. J Am Coll Cardiol. 2009;53:982-991.",
                    "2022 ESC Guidelines for Ventricular Arrhythmias and Sudden Cardiac Death. Eur Heart J. 2022."
                )
            )

            key.contains("sokolow") || key.contains("cornell") || key.contains("peguero") || key.contains("hvg") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'augmentation de la masse myocardique ventriculaire gauche amplifie les vecteurs électriques dirigés vers la gauche et l'arrière (ondes R hautes en V5-V6, DI, aVL et ondes S profondes en V1-V3) et retarde le temps d'apparition de la déflexion intrinsécoïde (> 50 ms en V5-V6).",
                diagnosticAndThresholdPearls = listOf(
                    "Indice de Peguero-Lo Presti (S la plus profonde + SV4 ≥ 28 mm chez l'homme, ≥ 23 mm chez la femme) : sensibilité supérieure (≈62%) à Sokolow-Lyon (≈25%) tout en conservant une spécificité > 90%.",
                    "Indice de Cornell (R aVL + S V3 > 28 mm H / > 20 mm F) et Produit de Cornell (> 2440 mm·ms) : meilleurs critères chez le sujet obèse ou âgé.",
                    "Surcharge systolique ('Strain pattern' : sous-décalage ST descendant asymétrique + inversion T en V5-V6, DI, aVL) : marqueur indépendant de fibrose myocardique et d'événements cardiovasculaires.",
                    " ⚠️ Un microvoltage des QRS associé à une HVG échographique doit faire suspecter immédiatement une Amylose Cardiaque (ATTR ou AL) !"
                ),
                practicalManagementSteps = listOf(
                    "Confirmer et quantifier l'HVG par échocardiographie transthoracique (Masse VG indexée > 115 g/m² H ou > 95 g/m² F, épaisseur relative des parois RWT > 0.42).",
                    "Privilégier les IEC / ARA2 et inhibiteurs calciques pour la régression de la masse VG chez l'hypertendu (recommandations ESC HTA 2024).",
                    "Éliminer une sténose aortique serrée (RAo) ou une cardiomyopathie hypertrophique (CMH sarcomérique) si SIV ≥ 15 mm."
                ),
                bibliographicReferences = listOf(
                    "Peguero JG et al. Electrocardiographic Criteria for the Diagnosis of Left Ventricular Hypertrophy. J Am Coll Cardiol. 2017;69:1694-1703.",
                    "Sokolow M, Lyon TP. The ventricular complex in left ventricular hypertrophy as obtained by unipolar precordial and limb leads. Am Heart J. 1949;37:161-186.",
                    "McEvoy JW et al. 2024 ESC Guidelines for the management of elevated blood pressure and hypertension. Eur Heart J. 2024."
                )
            )

            key.contains("wellens") || key.contains("de winter") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Ces deux syndromes électriques sont des 'Équivalents STEMI' traduisant une sténose sub-occlusive critique ou une occlusion-reperfusion instable de l'artère Interventriculaire Antérieure (IVA) proximale, à très haut risque d'infarctus antérieur étendu et de choc cardiogénique.",
                diagnosticAndThresholdPearls = listOf(
                    "Wellens Type A (25%) : Ondes T biphasiques (initialement positives puis négatives) en V2-V3 enregistré en période post-critique SANS douleur.",
                    "Wellens Type B (75%) : Ondes T profondément négatives (≥ 2-3 mm), symétriques en V2-V3 (souvent V1-V4), sans onde Q de nécrose et avec préservation des ondes R.",
                    "Pattern de De Winter (2% des occlusions IVA) : Sous-décalage ST ascendant ≥ 1-3 mm au point J de V1 à V6 se poursuivant par des ondes T géantes, positives, symétriques ('hyperaiguës') + sus-décalage ST de 0.5-1 mm en aVR."
                ),
                practicalManagementSteps = listOf(
                    " ⛔ CONTRE-INDICATION ABSOLUE À L'ÉPREUVE D'EFFORT : tout test ergométrique peut provoquer une occlusion aiguë complète de l'IVA et un arrêt cardiaque.",
                    "Pattern de De Winter (douleur en cours) : Coronarographie en urgence immédiate (protocole STEMI).",
                    "Syndrome de Wellens : Hospitalisation scopée, double antiagrégation + anticoagulation et coronarographie précoce."
                ),
                bibliographicReferences = listOf(
                    "de Zwaan C, Bär FW, Wellens HJ. Characteristic electrocardiographic pattern indicating a critical stenosis high in left anterior descending coronary artery in patients admitted because of impending myocardial infarction. Am Heart J. 1982;103:730-736.",
                    "de Winter RJ et al. A new ECG sign of proximal LAD occlusion. N Engl J Med. 2008;359:2071-2073.",
                    "2023 ESC Guidelines for the management of acute coronary syndromes. Eur Heart J. 2023."
                )
            )

            key.contains("daniel") || key.contains("embolie") || key.contains("pesi") || key.contains("wells") || key.contains("geneva") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Dans l'embolie pulmonaire aiguë, l'obstruction brutale du lit artériel pulmonaire (> 30-50%) provoque une post-charge aiguë du ventricule droit (cœur pulmonaire aigu), une dilatation du VD avec ischémie sous-endocardique de la paroi libre du VD et une compression septale du VG.",
                diagnosticAndThresholdPearls = listOf(
                    "Score ECG de Daniel (0-21 pts) : L'inversion des ondes T de V1 à V4 (jusqu'à 12 pts) est le signe électrique le mieux corrélé à la dysfonction VD échographique.",
                    "La tachycardie sinusale est le signe ECG le plus fréquent (40-70%), tandis que la triade classique S1Q3T3 de McGinn-White n'est présente que dans 15-25% des EP mais est très spécifique d'un cœur pulmonaire aigu.",
                    "Stratification ESC 2019 : Risque Élevé = Choc / Hypotension (PAS < 90 mmHg) ; Risque Intermédiaire-Élevé = sPESI ≥ 1 + Dysfonction VD Écho/Scanner + Troponine positive."
                ),
                practicalManagementSteps = listOf(
                    "EP à Haut Risque (Choc) : Anticoagulation par HNF IV immédiate + Thrombolyse systémique (rtPA 100 mg sur 2h ou 0.6 mg/kg en 15 min) ou embolectomie.",
                    "EP à Risque Intermédiaire-Élevé : Surveillance scopée rapprochée 48-72h, anticoagulation parentérale initiale (HBPM/Fondaparinux ou HNF), thrombolyse de sauvetage si dégradation hémodynamique.",
                    "Remplissage vasculaire très prudent (≤ 500 mL) car la surdistension du VD aggrave l'ischémie VD et l'interdépendance ventriculaire."
                ),
                bibliographicReferences = listOf(
                    "Daniel KR et al.gger. Assessment of cardiac stress from massive pulmonary embolism with 12-lead ECG. Chest. 2001;120:474-481.",
                    "Konstantinides SV et al. 2019 ESC Guidelines for the diagnosis and management of acute pulmonary embolism. Eur Heart J. 2020;41:543-603."
                )
            )

            key.contains("cmh") || key.contains("hcm") || key.contains("maron") || key.contains("brockenbrough") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "La Cardiomyopathie Hypertrophique (CMH) sarcomérique associe une hypertrophie asymétrique (souvent septale ≥ 15 mm, ou ≥ 13 mm chez les apparentés du 1er degré), une désorganisation myofibrillaire (substrat des TV/FV) et dans 70% des cas une obstruction dynamique de la chambre de chasse du VG (LVOTO) par effet Venturi et élongation des feuillets mitraux (SAM).",
                diagnosticAndThresholdPearls = listOf(
                    "Gradient LVOT significatif ≥ 30 mmHg au repos ; seuil d'indication invasive (myectomie de Morrow ou alcoolisation septale) ≥ 50 mmHg au repos ou après manœuvre de Valsalva / effort malgré traitement médical maximal.",
                    "Calculateur HCM Risk-SCD (ESC) : Score à 5 ans ≥ 6% = Indication Classe IIa de DAI en prévention primaire ; 4 à 6% = Classe IIb ; < 4% = non indiqué.",
                    "Marqueurs additionnels ESC 2023 : FEVG < 50% ('End-stage HCM'), anévrisme apical du VG, rehaussement tardif (LGE) étendu ≥ 15% de la masse VG à l'IRM."
                ),
                practicalManagementSteps = listOf(
                    "Traitement de 1re ligne de l'obstruction : Bêta-bloquants non vasodilatateurs titrés à dose maximale tolérée (ou Vérapamil/Diltiazem si contre-indication).",
                    "Traitement de 2e ligne : Disopyramide ou Mavacamten (inhibiteur allostérique de la myosine cardiaque, ESC 2023 Classe IIa) sous surveillance de la FEVG.",
                    "Arrêt formel des vasodilatateurs artériels/veineux (dérivés nitrés, dihydropyridines, IEC/ARA2), de la digoxine et de la déshydratation qui aggravent l'obstruction."
                ),
                bibliographicReferences = listOf(
                    "Arbelo E et al. 2023 ESC Guidelines for the management of cardiomyopathies. Eur Heart J. 2023;44:3503-3626.",
                    "O'Mahony C et al. A novel clinical risk prediction model for sudden cardiac death in hypertrophic cardiomyopathy (HCM Risk-SCD). Eur Heart J. 2014;35:2010-2020."
                )
            )

            key.contains("amylose") || key.contains("attr") || key.contains("gillmore") || key.contains("apical sparing") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'infiltration extracellulaire du myocarde par des fibrilles amyloïdes (transthyrétine TTR sauvage/héréditaire ou chaînes légères libres AL) entraîne un épaississement pariétal concentrique biventriculaire à cavité non dilatée, une restriction diastolique sévère et une discordance électro-échographique caractéristique.",
                diagnosticAndThresholdPearls = listOf(
                    "Red Flags cliniques : Syndrome du canal carpien bilatéral (précédant l'IC de 5-10 ans), rupture du tendon du biceps (signe de Popeye), canal lombaire étroit, dysautonomie, intolérance aux bêta-bloquants/IEC.",
                    "Écho Speckle Tracking : Gradient base-apex du Strain longitudinal avec préservation apicale ('Apical Sparing' / aspect en cocarde 'Cherry-on-top', ratio Apex / [Base+Mid] > 1.0).",
                    "Algorithme non-invasif de Gillmore : Scintigraphie osseuse (99mTc-DPD/PYP/HMDP) Grade Perugini 2 ou 3 + Absence totale de gammapathie monoclonale (Immunofixation sang/urines + Chaînes légères libres κ/λ normales) = Diagnostic d'Amylose ATTR posé SANS biopsie (VPP 100%)."
                ),
                practicalManagementSteps = listOf(
                    " ⚠️ Toujours éliminer en urgence une Amylose AL (urgence hématologique) par électrophorèse + immunofixation sérique et urinaire + dosage des chaînes légères libres.",
                    "Traitement spécifique ATTR : Tafamidis 61 mg/j (Classe I ESC pour NYHA I-II).",
                    "Éviter les bêta-bloquants (le débit cardiaque dépend de la fréquence cardiaque vu le volume d'éjection systolique fixe), les inhibiteurs calciques et la digoxine (qui se fixe aux fibrilles amyloïdes)."
                ),
                bibliographicReferences = listOf(
                    "Gillmore JD et al. Nonbiopsy Diagnosis of Cardiac Transthyretin Amyloidosis. Circulation. 2016;133:2404-2412.",
                    "Garcia-Pavia P et al. Diagnosis and treatment of cardiac amyloidosis: a position statement of the ESC Working Group on Myocardial and Pericardial Diseases. Eur Heart J. 2021;42:1554-1568."
                )
            )

            key.contains("dysplasie vd") || key.contains("davd") || key.contains("arvc") || key.contains("task force") || key.contains("padoue") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "La Cardiomyopathie Arythmogène du Ventricule Droit (DVDA / ARVC) résulte de mutations des protéines desmosomales (PKP2, DSP, DSG2, DSC2, JUP) entraînant un remplacement fibro-adipeux progressif de l'épicarde vers l'endocarde, générant des zones de conduction lente (onde Epsilon, TAD ≥ 55 ms) et des TV à retard gauche. Le diagnostic repose sur les 6 catégories des Critères Task Force Révisés 2010 (1 seul critère retenu par catégorie, Majeur primant sur Mineur).",
                diagnosticAndThresholdPearls = listOf(
                    "Cat. I Structure (Akinésie/dyskinésie/anévrisme VD REQUIS) : Majeur si Écho PLAX ≥ 32 mm (≥ 19 mm/m²), PSAX ≥ 36 mm (≥ 21 mm/m²), FAC ≤ 33%, ou IRM VTDVD ≥ 110 mL/m² (H) / ≥ 100 mL/m² (F) ou FEVD ≤ 40%.",
                    "Cat. II Tissulaire (Biopsie) : Myocytes résiduels < 60% (Majeur) ou 60–75% (Mineur) avec fibrose de remplacement.",
                    "Cat. III Repolarisation : Ondes T négatives V1–V3 (> 14 ans sans BBD complet = Majeur ; V1–V2 ou V4–V6 ou V1–V4 avec BBD = Mineur).",
                    "Cat. IV Dépolarisation : Onde Epsilon en V1–V3 (Majeur) ; TAD ≥ 55 ms en V1–V3 sans BBD ou SAECG positif (Mineur).",
                    "Cat. V Arythmies : TV BBG axe supérieur (Majeur) ; TV BBG axe inférieur/inconnu ou > 500 ESV/24h (Mineur).",
                    "Cat. VI Famille/Génétique : 1er degré confirmé ou mutation pathogène (Majeur) ; MS < 35 ans / 2e degré (Mineur). Definite = ≥2M ou 1M+≥2m ou ≥4m."
                ),
                practicalManagementSteps = listOf(
                    "Interdiction formelle et définitive des sports d'endurance et de compétition (Classe I ESC — l'exercice accélère la pénétrance et le risque de mort subite).",
                    "Bêta-bloquants chez tous les patients présentant des ESV fréquentes ou des TV (Sotalol ou Amiodarone en appoint).",
                    "Implantation d'un DAI en prévention secondaire post-TV/ACR ou selon le calculateur ARVC Risk en prévention primaire."
                ),
                bibliographicReferences = listOf(
                    "Marcus FI et al. Diagnosis of arrhythmogenic right ventricular cardiomyopathy/dysplasia: proposed modification of the Task Force Criteria. Circulation. 2010;121:1533-1541.",
                    "Corrado D et al. The Padua Criteria for the diagnosis of arrhythmogenic cardiomyopathy. Int J Cardiol. 2020;319:106-114."
                )
            )

            key.contains("h2fpef") || key.contains("hfpef") || key.contains("hfa-peff") || key.contains("diastolique") || key.contains("prvg") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'Insuffisance Cardiaque à FEVG Préservée (HFpEF, FEVG ≥ 50%) associe une altération de la relaxation active du VG et une augmentation de la rigidité passive myocardique, entraînant une élévation des pressions de remplissage du VG (PRVG) au repos ou dès l'effort, un remodelage de l'OG et une hypertension pulmonaire post-capillaire.",
                diagnosticAndThresholdPearls = listOf(
                    "Score H2FPEF (Reddy et al., 0-9 pts) : Heavy (IMC > 30 = 2 pts), Hypertensive (≥ 2 anti-HTA = 1 pt), Fibrillation atriale (3 pts), Pulmonary HTN (PAPs > 35 = 1 pt), Elder (> 60 ans = 1 pt), Filling pressure (E/e' > 9 = 1 pt). Score ≥ 6 : probabilité HFpEF > 90%.",
                    "Algorithme EACVI/ASE des PRVG : E/e' moyen > 14, e' septal < 7 cm/s ou latéral < 10 cm/s, Vmax IT > 2.8 m/s, Volume OG indexé (LAVI) > 34 mL/m².",
                    "Si 2 critères sur 3 sont positifs → PRVG élevées (Dysfonction diastolique Grade II). Si E/A ≥ 2.0 → Profil restrictif (Grade III)."
                ),
                practicalManagementSteps = listOf(
                    "Inhibiteurs de SGLT2 (Dapagliflozine 10 mg/j ou Empagliflozine 10 mg/j) : Recommandation ESC Classe I-A dans l'HFpEF et l'HFmrEF pour réduire les hospitalisations et la mortalité cardiovasculaire.",
                    "Diurétiques de l'anse à la dose minimale efficace en cas de signes congestifs.",
                    "Prise en charge étiologique et des comorbidités : contrôle strict de la TA, rythme/cadence de la FA, perte pondérale (agonistes GLP-1 si obésité), recherche d'amylose."
                ),
                bibliographicReferences = listOf(
                    "Reddy YNV et al. A Simple, Evidence-Based Approach to Help Guide Diagnosis of Heart Failure With Preserved Ejection Fraction (H2FPEF). Circulation. 2018;138:861-870.",
                    "Pieske B et al. How to diagnose heart failure with preserved ejection fraction: the HFA-PEFF diagnostic algorithm. Eur Heart J. 2019;40:3297-3317.",
                    "McDonagh TA et al. 2023 Focused Update of the 2021 ESC Guidelines for the diagnosis and treatment of acute and chronic heart failure. Eur Heart J. 2023;44:3627-3639."
                )
            )

            key.contains("valv") || key.contains("rao") || key.contains("sténose") || key.contains("pisa") || key.contains("prothèse") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'évaluation échocardiographique multiparamétrique (EACVI/ASE) intègre la morphologie valvulaire, les paramètres qualitatifs (couleur, profil Doppler continu), semi-quantitatifs (Vena Contracta, reflux veineux pulmonaire/hépatique) et quantitatifs (équation de continuité, méthode PISA avec SOR et Volume Régurgitant).",
                diagnosticAndThresholdPearls = listOf(
                    "Rétrécissement Aortique (RAo) serré : Vmax ≥ 4.0 m/s, Gradient moyen ≥ 40 mmHg, Surface aortique (SAo) ≤ 1.0 cm² (ou ≤ 0.6 cm²/m²) et Indice de perméabilité (ITV sous-Ao / ITV Ao) < 0.25.",
                    "RAo Bas-Débit Bas-Gradient (GMy < 40 mmHg, SAo ≤ 1.0 cm², VESi ≤ 35 mL/m²) : si FEVG < 50% → Écho Dobutamine faible dose (vrai serré si Vmax ≥ 4 m/s ou GMy ≥ 40 avec SAo ≤ 1.0 cm²) ; si FEVG ≥ 50% (paradoxal) → Score Calcique Scanner (> 2000 Agatston chez l'homme, > 1200 chez la femme).",
                    "Insuffisance Mitrale (IM) sévère : Vena Contracta ≥ 7 mm, SOR (EROA) ≥ 40 mm², Volume régurgitant ≥ 60 mL, inversion systolique du flux dans les veines pulmonaires."
                ),
                practicalManagementSteps = listOf(
                    "Discussion systématique en Heart Team (Cardiologue clinicien, Échographiste, Cardiologue interventionnel, Chirurgien cardiaque, Anesthésiste).",
                    "RAo serré symptomatique : TAVI (≥ 75 ans ou EuroSCORE II ≥ 8% / STS haut risque) vs Chirurgie de remplacement valvulaire aortique (< 75 ans et bas risque).",
                    "Éradication systématique des foyers infectieux bucco-dentaires et ORL avant toute intervention valvulaire."
                ),
                bibliographicReferences = listOf(
                    "Vahanian A et al. 2021 ESC/EACTS Guidelines for the management of valvular heart disease. Eur Heart J. 2022;43:561-632.",
                    "Lancellotti P et al. Multi-modality imaging assessment of native valvular regurgitation: an EACVI and ESC council of valvular heart disease position paper. Eur Heart J Cardiovasc Imaging. 2022;23:e171-e232."
                )
            )

            key.contains("duke") || key.contains("endocardite") || key.contains("masses") || key.contains("shunt") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'Endocardite Infectieuse (EI) résulte de la greffe d'un micro-organisme (Staphylocoques, Streptocoques oraux, Entérocoques, HACEK) sur l'endocarde valvulaire natif ou prothétique ou sur une sonde intracardiaque, formant des végétations friables emboligènes et des lésions destructrices périvalvulaires (abcès, pseudo-anévrisme, désinsertion).",
                diagnosticAndThresholdPearls = listOf(
                    "Critères de Duke-ISCVID / ESC 2023 : 2 Critères Majeurs, ou 1 Majeur + 3 Mineurs, ou 5 Mineurs = Endocardite Certaine.",
                    "L'ETO est indispensable (Classe I) si l'ETT est négative avec forte suspicion clinique, systématiquement en cas de prothèse valvulaire ou de matériel intracardiaque, et dès qu'une complication périvalvulaire est suspectée.",
                    "TEP-Scanner au 18F-FDG et Scanner cardiaque : Critères Majeurs d'imagerie ESC 2023 pour les endocardites sur prothèses valvulaires !"
                ),
                practicalManagementSteps = listOf(
                    "Réaliser au moins 3 paires d'hémocultures aérobies/anaérobies à 30 min d'intervalle AVANT toute antibiothérapie (sauf choc septique).",
                    "Indications chirurgicales urgentes (ESC 2023) : 1) Insuffisance cardiaque aiguë par fuite sévère/fistule, 2) Infection non contrôlée (abcès, bloc AV de novo, fièvre persistante > 7j, germes fongiques/BGN), 3) Prévention embolique (végétation ≥ 10 mm après embolie ou avec sténose/fuite sévère)."
                ),
                bibliographicReferences = listOf(
                    "Delgado V et al. 2023 ESC Guidelines for the management of endocarditis. Eur Heart J. 2023;44:3948-4042.",
                    "Fowler VG Jr et al. The 2023 Duke-International Society for Cardiovascular Infectious Diseases Criteria for Infective Endocarditis. Clin Infect Dis. 2023;77:518-526."
                )
            )

            key.contains("constrict") || key.contains("tamponnade") || key.contains("péricard") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Dans la tamponnade et la péricardite constrictive, le remplissage ventriculaire total est contraint par une enveloppe inextensible, créant une interdépendance ventriculaire respiratoire exagérée : à l'inspiration, l'augmentation du retour veineux droit déplace le septum interventriculaire vers le VG, faisant chuter le volume d'éjection gauche (pouls paradoxal).",
                diagnosticAndThresholdPearls = listOf(
                    "Algorithme de la Mayo Clinic (Welch et al.) pour Péricardite Constrictive vs Cardiomyopathie Restrictive : Annulus Reversus (e' médial ≥ e' latéral, ratio ≥ 0.9), e' médial ≥ 9 cm/s, et inversion télédiastolique expiratoire du flux sus-hépatique (ratio ≥ 0.79) ont une spécificité de 97% pour la constriction.",
                    "Signes écho de Tamponnade : Collapsus diastolique de l'OD (sensible) et proto-diastolique du VD (spécifique), variations respiratoires du flux mitral > 25% et tricuspide > 40%, VCI dilatée > 21 mm non compliante."
                ),
                practicalManagementSteps = listOf(
                    "Tamponnade : Drainage péricardique en urgence (péricardiocentèse écho-guidée sous-xiphoïdienne ou apicale, ou drainage chirurgical si hémopéricarde/purulent). Remplissage vasculaire en attente ; éviter la ventilation mécanique en pression positive et les diurétiques.",
                    "Péricardite aiguë : Aspirine (750-1000 mg x3/j) ou Ibuprofène (600 mg x3/j) + Colchicine (0.5 mg x2/j pendant 3 mois, ou x1/j si < 70 kg) + restriction d'effort jusqu'à normalisation CRP/ECG/Écho."
                ),
                bibliographicReferences = listOf(
                    "Welch TD et al. Echocardiographic diagnosis of constrictive pericarditis: Mayo Clinic criteria. Circ Cardiovasc Imaging. 2014;7:526-534.",
                    "Adler Y et al. 2015 ESC Guidelines for the diagnosis and management of pericardial diseases. Eur Heart J. 2015;36:2921-2964."
                )
            )

            key.contains("htap") || key.contains("cœur droit") || key.contains("tapse") || key.contains("swan") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "L'évaluation non invasive de la pression artérielle pulmonaire et du couplage ventriculo-artériel droit (TAPSE/PAPs) permet de dépister l'hypertension pulmonaire et de distinguer l'HTP post-capillaire (liée aux cardiopathies gauches, Groupe 2) de l'HTAP pré-capillaire.",
                diagnosticAndThresholdPearls = listOf(
                    "Seuils ESC/ERS 2022 d'Hypertension Pulmonaire au cathétérisme droit : PAP moyenne (PAPm) > 20 mmHg au repos. Pré-capillaire si PAPO ≤ 15 mmHg et RVP > 2 UW ; Post-capillaire si PAPO > 15 mmHg.",
                    "Probabilité échographique d'HTP (ESC 2022) : Vmax IT > 3.4 m/s = Probabilité Élevée ; Vmax IT 2.9–3.4 m/s (ou ≤ 2.8 m/s avec signes indirects : VD/VG > 1, aplatissement septal, TAPSE/PAPs < 0.55 mm/mmHg, TAcc pulmonaire < 105 ms).",
                    "Dysfonction systolique longitudinale du VD : TAPSE < 17 mm, Onde S' tricuspide DTI < 9.5 cm/s, FAC VD < 35%, Strain paroi libre VD < -20%."
                ),
                practicalManagementSteps = listOf(
                    "Optimiser la volémie (diurétiques si congestion droite) et traiter la cardiopathie gauche causale en cas d'HTP du Groupe 2.",
                    "Adresser en centre de référence HTAP pour cathétérisme cardiaque droit si suspicion d'HTAP pré-capillaire (Groupe 1) ou post-embolique chronique (Groupe 4).",
                    "Ne jamais prescrire de vasodilatateurs pulmonaires spécifiques (inhibiteurs PDE5, antagonistes de l'endothéline) dans l'HTP post-capillaire pure (risque d'OAP)."
                ),
                bibliographicReferences = listOf(
                    "Humbert M et al. 2022 ESC/ERS Guidelines for the diagnosis and treatment of pulmonary hypertension. Eur Heart J. 2022;43:3618-3731.",
                    "Rudski LG et al. Guidelines for the echocardiographic assessment of the right heart in adults. J Am Soc Echocardiogr. 2010;23:685-713."
                )
            )

            key.contains("aorte") || key.contains("dissection") || key.contains("adds") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Le Syndrome Aortique Aigu (Dissection aortique, Hématome intramural, Ulcère pénétrant athéromateux) résulte d'une brèche intimale avec clivage de la média par un faux chenal sous pression. Les dissections de Type A de Stanford (impliquant l'aorte ascendante) engagent le pronostic vital immédiat (mortalité de 1 à 2% par heure sans chirurgie) par rupture intrapéricardique (tamponnade), insuffisance aortique aiguë ou occlusion coronaire.",
                diagnosticAndThresholdPearls = listOf(
                    "Score ADDS-R (0-3 pts) : Condition prédisposante (Marfan, bicuspidie, anévrisme connu = 1 pt) + Douleur thoracique/dorsale brutale déchirante maximale d'emblée (1 pt) + Examen anormal (asymétrie tensionnelle > 20 mmHg, déficit de pouls, souffle d'IAo, déficit neuro = 1 pt).",
                    "Signes Écho (ETT/ETO) : Voile intimal mobile ('flap') séparant vrai et faux chenal, dilatation du culot aortique > 40-45 mm, épanchement péricardique, IAo aiguë.",
                    "Seuils chirurgicaux d'anévrisme de l'aorte ascendante : ≥ 55 mm dans la population générale ; ≥ 50 mm si syndrome de Marfan ou bicuspidie avec facteur de risque ; ≥ 45 mm si Marfan avec facteur de risque ou mutation TGFBR1/2 (Loeys-Dietz)."
                ),
                practicalManagementSteps = listOf(
                    "Contrôle hémodynamique anti-impulsif immédiat : Bêta-bloquant IV en 1re intention (Labetalol ou Esmolol) pour cible FC < 60 bpm PUIS vasodilatateur IV (Nicardipine) pour cible PAS 100-120 mmHg.",
                    " ⛔ Contre-indication absolue aux antithrombotiques / anticoagulants / thrombolytiques (toujours éliminer une dissection devant une douleur thoracique avec élargissement médiastinal ou asymétrie tensionnelle).",
                    "Dissection Stanford Type A : Appel immédiat du chirurgien cardiaque pour remplacement de l'aorte ascendante en urgence vitale."
                ),
                bibliographicReferences = listOf(
                    "Mazzolai L et al. 2024 ESC Guidelines for the management of peripheral arterial and aortic diseases. Eur Heart J. 2024;45:3538-3700.",
                    "Erbel R et al. 2014 ESC Guidelines on the diagnosis and treatment of aortic diseases. Eur Heart J. 2014;35:2873-2926."
                )
            )

            key.contains("grace") || key.contains("timi") || key.contains("heart") || key.contains("crusade") || key.contains("arc-hbr") || key.contains("dapt") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "La stratification combinée du risque ischémique (GRACE 2.0, TIMI, HEART) et du risque hémorragique (ARC-HBR, PRECISE-DAPT, CRUSADE) est la pierre angulaire des recommandations ESC 2023 sur les Syndromes Coronariens Aigus pour déterminer le délai de la coronarographie et la durée/intensité de la double antiagrégation plaquettaire (DAPT).",
                diagnosticAndThresholdPearls = listOf(
                    "Score GRACE > 140 dans le NSTEMI : Haut risque ischémique justifiant une stratégie invasive précoce (< 24h, ESC 2023).",
                    "Très Haut Risque NSTEMI (Coronarographie immédiate < 2h) : Instabilité hémodynamique/choc, douleur thoracique réfractaire au traitement médical, insuffisance cardiaque aiguë, arythmie ventriculaire maligne, ou sus-décalage ST en aVR avec sous-décalage diffus ≥ 6 dérivations.",
                    "Haut Risque Hémorragique (ARC-HBR ≥ 1 critère majeur ou ≥ 2 mineurs) : permet de raccourcir la DAPT à 1–3 mois suivie d'une monothérapie antiagrégante (Ticagrélor ou Clopidogrel)."
                ),
                practicalManagementSteps = listOf(
                    "SCA standard sans HBR : DAPT pendant 12 mois (Aspirine 75-100 mg/j + Prasugrel 10 mg/j ou Ticagrélor 90 mg x2/j ; Clopidogrel si haut risque hémorragique ou indication d'anticoagulation orale).",
                    "Association FA + Angioplastie (SCA) : Trithérapie courte (1 semaine en salle, max 1 mois si haut risque thrombotique) par AOD + Aspirine + Clopidogrel, puis Bithérapie AOD + Clopidogrel jusqu'à 12 mois, puis AOD seul au long cours.",
                    "Protection gastrique systématique par IPP (Pantoprazole 20-40 mg/j) sous DAPT ou bithérapie antithrombotique."
                ),
                bibliographicReferences = listOf(
                    "Byrne RA et al. 2023 ESC Guidelines for the management of acute coronary syndromes. Eur Heart J. 2023;44:3720-3826.",
                    "Urban P et al. Defining High Bleeding Risk in Patients Undergoing Percutaneous Coronary Intervention: A Consensus Document From the Academic Research Consortium for High Bleeding Risk (ARC-HBR). Circulation. 2019;140:240-261.",
                    "Fox KA et al. Prediction of risk of death and myocardial infarction in the six months after presentation with acute coronary syndrome (GRACE). BMJ. 2006;333:1091."
                )
            )

            key.contains("cha2ds2") || key.contains("has-bled") || key.contains("fibrillation") -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Les recommandations ESC 2024 sur la Fibrillation Atriale ont simplifié le score thromboembolique en **CHA2DS2-VA** (en retirant le critère Sexe féminin, qui est un modificateur de risque lié à l'âge mais ne justifie pas à lui seul une anticoagulation). Le score HAS-BLED identifie les facteurs de risque hémorragique modifiables à corriger.",
                diagnosticAndThresholdPearls = listOf(
                    "CHA2DS2-VA (ESC 2024) : ≥ 2 points = Anticoagulation orale recommandée (Classe I-A) ; 1 point = Anticoagulation orale à envisager (Classe IIa) ; 0 point = Pas d'anticoagulant.",
                    "Privilégier les Anticoagulants Oraux Directs (AOD : Apixaban, Rivaroxaban, Dabigatran, Édoxaban) par rapport aux AVK, sauf en cas de Rétrécissement Mitral modéré à sévère ou de Prothèse Valvulaire Mécanique (indication exclusive aux AVK).",
                    "Un score HAS-BLED ≥ 3 ne contre-indique PAS l'anticoagulation orale, mais impose de corriger les facteurs modifiables (HTA non contrôlée, AINS, alcool, INR labile) et de rapprocher le suivi."
                ),
                practicalManagementSteps = listOf(
                    "Critères de réduction de dose de l'Apixaban (2.5 mg x2/j au lieu de 5 mg x2/j) : au moins 2 critères sur 3 parmi Âge ≥ 80 ans, Poids ≤ 60 kg, Créatininémie ≥ 133 µmol/L (15 mg/L).",
                    "Rivaroxaban : 15 mg/j au cours du repas si DFG (Cockcroft) entre 15 et 49 mL/min.",
                    "Stratégie AF-CARE (ESC 2024) : C (Comorbidités & FdR), A (Avoid stroke - Anticoagulation), R (Reduce symptoms by Rate & Rhythm control), E (Evaluation & dynamic reassessment)."
                ),
                bibliographicReferences = listOf(
                    "Van Gelder IC et al. 2024 ESC Guidelines for the management of atrial fibrillation. Eur Heart J. 2024;45:3314-3414.",
                    "Pisters R et al. A novel user-friendly score (HAS-BLED) to assess 1-year risk of major bleeding in patients with atrial fibrillation. Chest. 2010;138:1093-1100."
                )
            )

            else -> CardiologyEncyclopediaEntry(
                physiopathologyAndRationale = "Cet outil diagnostique et pronostique fait partie du référentiel clinique de la Super-Application CardioWard, permettant une évaluation standardisée, reproductible et fondée sur les preuves au lit du patient en secteur aigu, en salle d'hospitalisation et en consultation spécialisée.",
                diagnosticAndThresholdPearls = listOf(
                    "Toujours intégrer le résultat du score ou de l'algorithme avec l'examen clinique complet, la cinétique biologique (Troponine hs, NT-proBNP, DFG, Kaliémie) et l'échocardiographie Doppler.",
                    "Réévaluer dynamiquement le score après stabilisation hémodynamique ou revascularisation.",
                    "Utilisez le bouton « Copier Synthèse » en haut de cette fenêtre pour insérer directement le résultat dans l'observation médicale ou le rapport CHU."
                ),
                practicalManagementSteps = listOf(
                    "Documenter le score calculé et la classe de recommandation ESC dans le dossier patient.",
                    "Adapter les posologies thérapeutiques à la fonction rénale, à la kaliémie et au profil hémodynamique."
                ),
                bibliographicReferences = listOf(
                    "European Society of Cardiology (ESC) Clinical Practice Guidelines (2021–2024).",
                    "European Association of Cardiovascular Imaging (EACVI) / American Society of Echocardiography (ASE) Recommendations.",
                    "Société Française de Cardiologie (SFC) — Référentiel de Cardiologie et Soins Intensifs Cardiaques."
                )
            )
        }
    }
}

/**
 * Fenêtre Dédiée Plein Écran (Sans Toggle en ligne) pour chaque Score, Signe, Guide ECG ou Guide Écho.
 * Inclut :
 * 1) Le calculateur / algorithme interactif complet
 * 2) Les explications physiopathologiques, critères diagnostiques et pièges cliniques
 * 3) Les références bibliographiques officielles (ESC / AHA / EACVI / SFC)
 * 4) Un bouton 1-clic pour copier la synthèse dans le presse-papiers / rapport médical
 */
@Composable
fun DedicatedClinicalToolWindowDialog(
    badge: String,
    title: String,
    subtitle: String,
    liveMetricBadge: String? = null,
    isMetricAlert: Boolean = false,
    accentColor: Color,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val cardioColors = CardioTheme.colors
    val encyclopedia = remember(badge, title) {
        CardiologySuperAppEncyclopedia.lookupClinicalReference(badge, title)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.99f)
                .fillMaxHeight(0.95f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Dedicated Window Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(cardioColors.headerGradientStart, cardioColors.headerGradientEnd)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = accentColor.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = badge,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = {
                                        val summaryToCopy = buildString {
                                            appendLine("[$badge] $title")
                                            if (liveMetricBadge != null) appendLine("Résultat : $liveMetricBadge")
                                            appendLine("Critères : $subtitle")
                                            appendLine("Réf : ${encyclopedia.bibliographicReferences.firstOrNull().orEmpty()}")
                                        }.trim()
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("CARDIOWARD_SCORE", summaryToCopy))
                                        Toast.makeText(context, "Synthèse copiée dans le presse-papiers !", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.14f),
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Copier", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(Color.White.copy(alpha = 0.18f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Fermer", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = subtitle,
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Scrollable Window Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Interactive Calculator / Algorithm Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, cardioColors.cardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            content = content
                        )
                    }

                    // 2. Large ASE / EACVI Algorithm Flowchart / Waveform / Geometric Vector Figure
                    ClinicalAlgorithmFigureForTopic(badge = badge, title = title)

                    // 3. Physiopathology, Diagnostic Pearls & Practical Management Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardioColors.infoContainer.copy(alpha = 0.45f)),
                        border = BorderStroke(1.dp, cardioColors.info.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🔬 PHYSIOPATHOLOGIE, PERLES DIAGNOSTIQUES & CONDUITE À TENIR",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = cardioColors.info
                            )
                            Text(
                                text = encyclopedia.physiopathologyAndRationale,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 17.sp
                            )

                            HorizontalDivider(color = cardioColors.cardBorder)

                            Text(
                                text = "📌 Seuils Critiques, Sensibilité/Spécificité & Pièges à Éviter :",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = cardioColors.info
                            )
                            encyclopedia.diagnosticAndThresholdPearls.forEach { pearl ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Text("• ", fontWeight = FontWeight.ExtraBold, color = cardioColors.info, fontSize = 12.sp)
                                    Text(pearl, fontSize = 11.8.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 16.sp)
                                }
                            }

                            HorizontalDivider(color = cardioColors.cardBorder)

                            Text(
                                text = "🩺 Conduite à Tenir Pratique au Lit du Malade :",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = cardioColors.stable
                            )
                            encyclopedia.practicalManagementSteps.forEach { step ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Text("▸ ", fontWeight = FontWeight.ExtraBold, color = cardioColors.stable, fontSize = 12.sp)
                                    Text(step, fontSize = 11.8.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 16.sp)
                                }
                            }
                        }
                    }

                    // 3. Official Bibliographic References Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, cardioColors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "📚 RÉFÉRENCES BIBLIOGRAPHIQUES OFFICIELLES (ESC / AHA / EACVI / SFC)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            encyclopedia.bibliographicReferences.forEachIndexed { idx, ref ->
                                Text(
                                    text = "[${idx + 1}] $ref",
                                    fontSize = 11.2.sp,
                                    color = cardioColors.subtleText,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                // Bottom Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, cardioColors.cardBorder),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("Fermer la Fenêtre", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * MODULE SUPER-APP 1 : CALCULATEUR POUSSE-SERINGUES ÉLECTRIQUES (PSE) & DROGUES D'URGENCE
 * Chaque protocole s'ouvre dans sa propre fenêtre dédiée avec calculateur mL/h adapté au poids du patient.
 */
@Composable
fun IcuSyringePumpPseView(chart: PatientCompleteChart?) {
    var weightKgText by remember(chart?.patient?.weightKg) {
        mutableStateOf((chart?.patient?.weightKg ?: 75f).toInt().toString())
    }
    val weightKg = weightKgText.toFloatOrNull()?.coerceIn(30f, 180f) ?: 75f
    var activeToolId by remember { mutableStateOf<String?>(null) }
    val cardioColors = CardioTheme.colors
    val scheme = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Patient Weight Bar
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardioColors.headerGradientStart),
            border = BorderStroke(1.dp, cardioColors.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "💉 PSE Cardio (10 protocoles)",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        "Débits mL/h automatiques selon poids",
                        color = Color(0xFF93C5FD),
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                OutlinedTextField(
                    value = weightKgText,
                    onValueChange = { weightKgText = it },
                    modifier = Modifier.width(105.dp),
                    label = { Text("Poids (kg)", color = Color(0xFF93C5FD), fontSize = 10.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF64748B)
                    )
                )
            }
        }

        // 1. Noradrénaline (Levophed)
        var noraDoseUgKgMin by remember { mutableFloatStateOf(0.20f) }
        var noraDilutionMgPer50Ml by remember { mutableFloatStateOf(8f) } // 8 mg / 48-50 mL = 0.16 mg/mL (or 16 mg / 50 mL)
        val noraMgPerHour = (noraDoseUgKgMin * weightKg * 60f) / 1000f
        val noraMlPerHour = (noraMgPerHour / noraDilutionMgPer50Ml) * 50f

        ToggleableClinicalListCard(
            badge = "PSE 1 • VASOPRESSEUR",
            title = "Noradrénaline (Levophed) IVSE — Choc Cardiogénique / Septique",
            subtitle = "Dilution Standard (${noraDilutionMgPer50Ml.toInt()} mg/50 mL) • Table µg/kg/min ↔ mg/h ↔ mL/h • Cible PAM ≥ 65 mmHg",
            liveMetricBadge = String.format(Locale.US, "%.1f mL/h (%.2f mg/h)", noraMlPerHour, noraMgPerHour),
            isMetricAlert = noraDoseUgKgMin >= 0.5f,
            accentColor = cardioColors.critical,
            expanded = activeToolId == "PSE_NORA",
            onToggle = { activeToolId = if (activeToolId == "PSE_NORA") null else "PSE_NORA" }
        ) {
            Text("Sélectionnez la dilution de la seringue de 50 mL :", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(8f to "8 mg / 50 mL (0.16 mg/mL)", 16f to "16 mg / 50 mL (0.32 mg/mL)", 4f to "4 mg / 50 mL (0.08 mg/mL)").forEach { (mg, lbl) ->
                    FilterChip(
                        selected = noraDilutionMgPer50Ml == mg,
                        onClick = { noraDilutionMgPer50Ml = mg },
                        label = { Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Text(
                "Posologie : ${String.format(Locale.US, "%.2f", noraDoseUgKgMin)} µg/kg/min (Poids : ${weightKg.toInt()} kg)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = cardioColors.critical
            )
            Slider(
                value = noraDoseUgKgMin,
                onValueChange = { noraDoseUgKgMin = it },
                valueRange = 0.05f..1.50f
            )
            Surface(
                color = cardioColors.criticalContainer,
                border = BorderStroke(1.dp, cardioColors.critical.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "VITESSE PSE À PROGRAMMER : ${String.format(Locale.US, "%.1f", noraMlPerHour)} mL/h",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = cardioColors.critical
                    )
                    Text(
                        "Soit ${String.format(Locale.US, "%.2f", noraMgPerHour)} mg/h (${String.format(Locale.US, "%.2f", noraDoseUgKgMin)} µg/kg/min pour ${weightKg.toInt()} kg)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Text(
                        "• Table rapide (${noraDilutionMgPer50Ml.toInt()} mg/50 mL) : 0.1 µg/kg/min = ${String.format(Locale.US, "%.1f", (0.1f * weightKg * 60f / 1000f) / noraDilutionMgPer50Ml * 50f)} mL/h | 0.25 µg/kg/min = ${String.format(Locale.US, "%.1f", (0.25f * weightKg * 60f / 1000f) / noraDilutionMgPer50Ml * 50f)} mL/h | 0.5 µg/kg/min = ${String.format(Locale.US, "%.1f", (0.5f * weightKg * 60f / 1000f) / noraDilutionMgPer50Ml * 50f)} mL/h",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Dobutamine (Dobutrex)
        var dobuDoseUgKgMin by remember { mutableFloatStateOf(5.0f) }
        val dobuMlPerHour = (dobuDoseUgKgMin * weightKg * 60f) / 5000f // 250 mg / 50 mL = 5000 µg/mL

        ToggleableClinicalListCard(
            badge = "PSE 2 • INOTROPE POSITIF",
            title = "Dobutamine (Dobutrex) IVSE — Bas Débit & Choc Cardiogénique",
            subtitle = "Dilution standard : 1 flacon de 250 mg dans 50 mL (5 mg/mL = 5000 µg/mL) • 2.5 à 20 µg/kg/min",
            liveMetricBadge = String.format(Locale.US, "%.1f mL/h (%.1f µg/kg/min)", dobuMlPerHour, dobuDoseUgKgMin),
            isMetricAlert = dobuDoseUgKgMin >= 15f,
            accentColor = cardioColors.warning,
            expanded = activeToolId == "PSE_DOBU",
            onToggle = { activeToolId = if (activeToolId == "PSE_DOBU") null else "PSE_DOBU" }
        ) {
            Text(
                "Posologie : ${String.format(Locale.US, "%.1f", dobuDoseUgKgMin)} µg/kg/min (Poids : ${weightKg.toInt()} kg)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = cardioColors.warning
            )
            Slider(
                value = dobuDoseUgKgMin,
                onValueChange = { dobuDoseUgKgMin = it },
                valueRange = 2.0f..20.0f
            )
            Surface(
                color = cardioColors.warningContainer,
                border = BorderStroke(1.dp, cardioColors.warning.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "VITESSE PSE (250 mg / 50 mL) : ${String.format(Locale.US, "%.1f", dobuMlPerHour)} mL/h",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = cardioColors.warning
                    )
                    Text(
                        "Astuce mentale PSE : Débit (mL/h) = [Dose (µg/kg/min) × Poids (kg) × 6] / 500",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Text(
                        "• Repères pour ${weightKg.toInt()} kg : 2.5 µg/kg/min = ${String.format(Locale.US, "%.1f", 2.5f * weightKg * 60f / 5000f)} mL/h | 5 µg/kg/min = ${String.format(Locale.US, "%.1f", 5f * weightKg * 60f / 5000f)} mL/h | 10 µg/kg/min = ${String.format(Locale.US, "%.1f", 10f * weightKg * 60f / 5000f)} mL/h | 15 µg/kg/min = ${String.format(Locale.US, "%.1f", 15f * weightKg * 60f / 5000f)} mL/h",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. Lévosimendan (Simdax)
        var levoDoseUgKgMin by remember { mutableFloatStateOf(0.10f) }
        val levoMlPerHour = (levoDoseUgKgMin * weightKg * 60f) / 50f // 12.5 mg in 250 mL G5% = 50 µg/mL (or 12.5 mg in 500 mL = 25 µg/mL)

        ToggleableClinicalListCard(
            badge = "PSE 3 • INODILATATEUR CALCIQUE",
            title = "Lévosimendan (Simdax) — Choc Cardiogénique / Sevrage Dobutamine",
            subtitle = "Dilution : 1 flacon 12.5 mg dans 250 mL G5% (50 µg/mL) • Perfusion de 24h (effet actif 7–9 jours via OR-1896)",
            liveMetricBadge = String.format(Locale.US, "%.1f mL/h (%.2f µg/kg/min)", levoMlPerHour, levoDoseUgKgMin),
            isMetricAlert = false,
            accentColor = scheme.primary,
            expanded = activeToolId == "PSE_LEVO",
            onToggle = { activeToolId = if (activeToolId == "PSE_LEVO") null else "PSE_LEVO" }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.05f to "0.05 µg/kg/min (Prudent)", 0.10f to "0.10 µg/kg/min (Standard)", 0.20f to "0.20 µg/kg/min (Max)").forEach { (d, lbl) ->
                    FilterChip(
                        selected = levoDoseUgKgMin == d,
                        onClick = { levoDoseUgKgMin = d },
                        label = { Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Surface(
                color = scheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "DÉBIT (12.5 mg / 250 mL G5%) : ${String.format(Locale.US, "%.1f", levoMlPerHour)} mL/h",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = scheme.primary
                    )
                    Text(
                        "• Si dilué dans 500 mL G5% (25 µg/mL) : ${String.format(Locale.US, "%.1f", levoMlPerHour * 2f)} mL/h\n" +
                            "• ⚠️ PAS DE BOLUS de charge IV (risque d'hypotension sévère). Corriger la kaliémie (K+ ≥ 4.0 mmol/L) et l'hypovolémie avant début.",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Isoprénaline (Isuprel)
        var isuprelMgPerHour by remember { mutableFloatStateOf(0.04f) }
        val isuprelMlPerHour = (isuprelMgPerHour / 1.0f) * 50f // 5 ampoules (1 mg) / 50 mL G5% = 0.02 mg/mL (20 µg/mL)

        ToggleableClinicalListCard(
            badge = "PSE 4 • CHRONOTROPE BÊTA+",
            title = "Isoprénaline (Isuprel) — BAV Complet & Torsades de Pointes",
            subtitle = "Dilution PSE : 5 ampoules de 0.2 mg (soit 1 mg) dans 50 mL G5% à l'abri de la lumière (20 µg/mL)",
            liveMetricBadge = String.format(Locale.US, "%.1f mL/h (%.2f mg/h)", isuprelMlPerHour, isuprelMgPerHour),
            isMetricAlert = false,
            accentColor = cardioColors.stable,
            expanded = activeToolId == "PSE_ISUPREL",
            onToggle = { activeToolId = if (activeToolId == "PSE_ISUPREL") null else "PSE_ISUPREL" }
        ) {
            Text(
                "Débit : ${String.format(Locale.US, "%.2f", isuprelMgPerHour)} mg/h (${(isuprelMgPerHour * 1000f / 60f).toInt()} µg/min)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = cardioColors.stable
            )
            Slider(
                value = isuprelMgPerHour,
                onValueChange = { isuprelMgPerHour = it },
                valueRange = 0.01f..0.20f
            )
            Surface(
                color = cardioColors.stableContainer,
                border = BorderStroke(1.dp, cardioColors.stable.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "VITESSE PSE (1 mg / 50 mL G5%) : ${String.format(Locale.US, "%.1f", isuprelMlPerHour)} mL/h",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = cardioColors.stable
                    )
                    Text(
                        "• BAV III syncopal : titrer pour FC cible 60–70 bpm en attendant l'implantation du stimulateur cardiaque.\n" +
                            "• Orage de Torsades de Pointes sur QT long acquis/bradycardie : titrer pour FC cible 90–110 bpm (raccourcit le QTc).",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // 5. Nicardipine (Loxen) & Trinitrine (Risordan) IVSE
        var loxenMgPerHour by remember { mutableFloatStateOf(2.0f) }
        var risordanMgPerHour by remember { mutableFloatStateOf(2.0f) }

        ToggleableClinicalListCard(
            badge = "PSE 5 • ANTIHYPERTENSEURS & NITRÉS",
            title = "Nicardipine (Loxen) & Trinitrine (Risordan) IVSE — OAP (SCAPE) & Urgences HTA",
            subtitle = "Loxen pur (50 mg/50 mL = 1 mg/mL) • Risordan pur (50 mg/50 mL = 1 mg/mL) • Titration rapide",
            liveMetricBadge = "Loxen ${loxenMgPerHour.toInt()} mL/h • TNT ${risordanMgPerHour.toInt()} mL/h",
            isMetricAlert = false,
            accentColor = cardioColors.info,
            expanded = activeToolId == "PSE_LOXEN_TNT",
            onToggle = { activeToolId = if (activeToolId == "PSE_LOXEN_TNT") null else "PSE_LOXEN_TNT" }
        ) {
            Text("1) Nicardipine (Loxen) — 5 amp de 10 mg/10 mL pures = 50 mg / 50 mL (1 mg = 1 mL) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            Slider(value = loxenMgPerHour, onValueChange = { loxenMgPerHour = it }, valueRange = 1f..10f)
            Text(
                "• Débit Loxen : ${String.format(Locale.US, "%.1f", loxenMgPerHour)} mg/h = ${String.format(Locale.US, "%.1f", loxenMgPerHour)} mL/h (Débuter à 2 mg/h, palier de 1 mg/h toutes les 10-15 min, max 10 mg/h).",
                fontSize = 11.5.sp,
                color = cardioColors.info,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(color = cardioColors.cardBorder)
            Text("2) Dinitrate d'Isosorbide (Risordan) / Trinitrine — 50 mg / 50 mL (1 mg = 1 mL) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            Slider(value = risordanMgPerHour, onValueChange = { risordanMgPerHour = it }, valueRange = 1f..10f)
            Text(
                "• Débit Risordan/TNT : ${String.format(Locale.US, "%.1f", risordanMgPerHour)} mg/h = ${String.format(Locale.US, "%.1f", risordanMgPerHour)} mL/h (Dans l'OAP hypertensif SCAPE : bolus 2–3 mg IVD répété puis 2 à 8 mg/h en surveillant PAS ≥ 110 mmHg).",
                fontSize = 11.5.sp,
                color = cardioColors.info,
                fontWeight = FontWeight.Bold
            )
        }

        // 6. Héparine Non Fractionnée (HNF) IVSE
        val hnfBolusUi = (weightKg * 60f).toInt().coerceAtMost(5000)
        val hnfMaintUiPerHour = (weightKg * 18f).toInt()
        val hnfMaintUiPer24h = hnfMaintUiPerHour * 24
        val hnfMlPerHour = hnfMaintUiPerHour / 500f // 25 000 UI / 50 mL = 500 UI/mL

        ToggleableClinicalListCard(
            badge = "PSE 6 • ANTICOAGULATION IV",
            title = "Héparine Non Fractionnée (HNF) IVSE — SCA, EP, Thrombose & Prothèse Mécanique",
            subtitle = "Seringue 25 000 UI / 50 mL (500 UI/mL) • Bolus + Entretien adapté au poids & Nomogramme Anti-Xa / TCA",
            liveMetricBadge = String.format(Locale.US, "%.1f mL/h (%d UI/h)", hnfMlPerHour, hnfMaintUiPerHour),
            isMetricAlert = false,
            accentColor = cardioColors.info,
            expanded = activeToolId == "PSE_HNF",
            onToggle = { activeToolId = if (activeToolId == "PSE_HNF") null else "PSE_HNF" }
        ) {
            Surface(
                color = cardioColors.infoContainer,
                border = BorderStroke(1.dp, cardioColors.info.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        "POUR ${weightKg.toInt()} KG (Seringue 25 000 UI / 50 mL = 500 UI/mL) :",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = cardioColors.info
                    )
                    Text("• Bolus initial IVD (SCA / EP) : $hnfBolusUi UI (60 UI/kg, max 4000-5000 UI)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                    Text(
                        "• Entretien IVSE (18 UI/kg/h) : $hnfMaintUiPerHour UI/h = $hnfMaintUiPer24h UI/24h → VITESSE PSE = ${String.format(Locale.US, "%.1f", hnfMlPerHour)} mL/h",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cardioColors.info
                    )
                    Text(
                        "• Contrôle Anti-Xa HNF (cible 0.30–0.70 UI/mL) ou Ratio TCA (cible 1.5–2.5) à H6 après le début et 6h après chaque modification.\n" +
                            "• Surveillance des Plaquettes 2x/semaine (dépistage TIH de type II entre J5 et J21).",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // 7. Furosémide (Lasilix) IVSE Forte Dose & Algorithme Diurétique ESC
        var lasilixMgPer24h by remember { mutableFloatStateOf(250f) }
        val lasilixMlPerHour = (lasilixMgPer24h / 250f) * 48f / 24f // 250 mg / 48 mL = 2 mL/h for 250 mg/24h

        ToggleableClinicalListCard(
            badge = "PSE 7 • DÉCONGESTION & RÉSISTANCE DIURÉTIQUE",
            title = "Furosémide (Lasilix) IVSE Forte Dose & Algorithme Natriurèse ESC",
            subtitle = "Ampoule spéciale 250 mg / 25 mL ramenée à 48 mL (5.2 mg/mL) • Protocole Diurèse H6 & Na+ urinaire H2",
            liveMetricBadge = String.format(Locale.US, "%.0f mg/24h (%.1f mL/h)", lasilixMgPer24h, lasilixMlPerHour),
            isMetricAlert = false,
            accentColor = scheme.secondary,
            expanded = activeToolId == "PSE_LASILIX",
            onToggle = { activeToolId = if (activeToolId == "PSE_LASILIX") null else "PSE_LASILIX" }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(125f to "125 mg/24h (1 mL/h)", 250f to "250 mg/24h (2 mL/h)", 500f to "500 mg/24h (4 mL/h)").forEach { (mg, lbl) ->
                    FilterChip(
                        selected = lasilixMgPer24h == mg,
                        onClick = { lasilixMgPer24h = mg },
                        label = { Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Surface(
                color = scheme.secondaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, scheme.secondary.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        "PROTOCOLE ESC DE DÉCONGESTION EN OAP / ICA :",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = scheme.secondary
                    )
                    Text(
                        "1. Bolus IV initial : Naïf de diurétique = 20–40 mg IVD ; Déjà sous Lasilix PO = 1 à 2 × la dose orale quotidienne en IV.\n" +
                            "2. Évaluation précoce : Natriurèse sur échantillon à H2 (< 50–70 mmol/L) ou Diurèse horaire à H6 (< 100–150 mL/h) = réponse insuffisante.\n" +
                            "3. Escalade : Doubler la dose IV ou passer en PSE continu (${lasilixMgPer24h.toInt()} mg/24h à l'abri de la lumière) + blocage séquentiel du néphron (Acétazolamide 500 mg IV/j pendant 3j selon étude ADVOR, ou Hydrochlorothiazide 25-50 mg).",
                        fontSize = 11.5.sp,
                        color = scheme.onSurface,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // 8. Amiodarone (Cordarone) IV
        ToggleableClinicalListCard(
            badge = "PSE 8 • ANTIARYTHMIQUE CLASSE III",
            title = "Amiodarone (Cordarone) IV — Orage Rythmique, TV & FA Mal Tolérée",
            subtitle = "Dilution EXCLUSIVE dans du Sérum Glucosé 5% (précipite dans le NaCl 0.9%) • Voie veineuse centrale pour l'entretien",
            liveMetricBadge = "Charge 300 mg / 30 min",
            isMetricAlert = false,
            accentColor = scheme.primary,
            expanded = activeToolId == "PSE_CORDARONE",
            onToggle = { activeToolId = if (activeToolId == "PSE_CORDARONE") null else "PSE_CORDARONE" }
        ) {
            Surface(
                color = scheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Dose de Charge IV (TV / FA rapide) : 2 ampoules (300 mg, ou 5 mg/kg) dans 250 mL de G5% en 20 à 60 minutes.", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = scheme.onSurface)
                    Text("• Arrêt Cardiaque (FV/TV sans pouls réfractaire après 3 chocs) : 300 mg IVD puis 150 mg IVD après le 5e choc.", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = cardioColors.critical)
                    Text("• Entretien IVSE sur 24h : 6 à 8 ampoules (900 à 1200 mg/24h) dans 500 mL de G5% sur Voie Veineuse Centrale (veinotoxicité périphérique sévère si concentration > 2 mg/mL).", fontSize = 11.8.sp, color = scheme.onSurface)
                    Text("• Surveillance : ECG quotidien (allongement du QTc, bradycardie), kaliémie ≥ 4.0 mmol/L, bilan hépatique (cytolyse aiguë rare aux solvants Polysorbate 80).", fontSize = 11.5.sp, color = scheme.onSurfaceVariant)
                }
            }
        }

        // 9. Fibrinolyse STEMI (Ténectéplase Métalyse & Altéplase Actilyse)
        var patientAgeOver75 by remember(chart?.patient?.age) {
            mutableStateOf((chart?.patient?.age ?: 60) >= 75)
        }
        val fullTnKUnits = when {
            weightKg < 60f -> 6000
            weightKg < 70f -> 7000
            weightKg < 80f -> 8000
            weightKg < 90f -> 9000
            else -> 10000
        }
        val effectiveTnKUnits = if (patientAgeOver75) fullTnKUnits / 2 else fullTnKUnits
        val effectiveTnKMg = effectiveTnKUnits / 200f
        val effectiveTnKMl = effectiveTnKUnits / 1000f

        ToggleableClinicalListCard(
            badge = "PSE 9 • THROMBOLYSE STEMI & EP",
            title = "Fibrinolyse IV : Ténectéplase (Métalyse) & Altéplase (Actilyse)",
            subtitle = "Calculateur de bolus par tranche de poids • Réduction demi-dose ≥ 75 ans (STREAM) • Checklist contre-indications",
            liveMetricBadge = "${effectiveTnKUnits} UI (${String.format(Locale.US, "%.1f", effectiveTnKMl)} mL)",
            isMetricAlert = true,
            accentColor = scheme.primary,
            expanded = activeToolId == "PSE_THROMBOLYSE",
            onToggle = { activeToolId = if (activeToolId == "PSE_THROMBOLYSE") null else "PSE_THROMBOLYSE" }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = patientAgeOver75, onCheckedChange = { patientAgeOver75 = it })
                Text("Patient âgé de ≥ 75 ans (Demi-dose de Ténectéplase selon protocole STREAM / ESC 2023)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = scheme.primary)
            }
            Surface(
                color = cardioColors.criticalContainer,
                border = BorderStroke(1.dp, cardioColors.critical.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        "TÉNECTÉPLASE (MÉTALYSE) — BOLUS IVD EN 10 SECONDES (${weightKg.toInt()} kg) :",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = cardioColors.critical
                    )
                    Text(
                        "Dose à injecter : $effectiveTnKUnits UI = ${String.format(Locale.US, "%.1f", effectiveTnKMg)} mg = ${String.format(Locale.US, "%.1f", effectiveTnKMl)} mL",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = cardioColors.critical
                    )
                    Text(
                        "• Co-traitements STEMI : Aspirine 150–300 mg + Clopidogrel (300 mg si < 75 ans ; 75 mg sans charge si ≥ 75 ans) + Énoxaparine (30 mg bolus IV puis 1 mg/kg SC/12h si < 75 ans ; 0.75 mg/kg SC/12h sans bolus IV si ≥ 75 ans).\n" +
                            "• Transfert immédiat vers centre de coronarographie : Angioplastie de sauvetage si échec de reperfusion à 60–90 min (régression ST < 50%), sinon coronarographie systématique entre H2 et H24.",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // 10. Adrénaline IVSE & Choc Anaphylactique / Cardiogénique Réfractaire
        var adrenaDoseUgKgMin by remember { mutableFloatStateOf(0.15f) }
        val adrenaMgPerHour = (adrenaDoseUgKgMin * weightKg * 60f) / 1000f
        val adrenaMlPerHour = (adrenaMgPerHour / 10f) * 50f // 10 mg / 50 mL = 0.2 mg/mL

        ToggleableClinicalListCard(
            badge = "PSE 10 • INOTROPE & VASOPRESSEUR",
            title = "Adrénaline (Épinéphrine) IVSE — Choc Réfractaire & Post-ACR",
            subtitle = "Dilution PSE : 10 mg dans 50 mL (0.2 mg/mL) • Calculateur µg/kg/min ↔ mg/h ↔ mL/h",
            liveMetricBadge = String.format(Locale.US, "%.1f mL/h (%.2f mg/h)", adrenaMlPerHour, adrenaMgPerHour),
            isMetricAlert = adrenaDoseUgKgMin >= 0.3f,
            accentColor = cardioColors.critical,
            expanded = activeToolId == "PSE_ADRENA",
            onToggle = { activeToolId = if (activeToolId == "PSE_ADRENA") null else "PSE_ADRENA" }
        ) {
            Text(
                "Posologie : ${String.format(Locale.US, "%.2f", adrenaDoseUgKgMin)} µg/kg/min (Poids : ${weightKg.toInt()} kg)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = cardioColors.critical
            )
            Slider(value = adrenaDoseUgKgMin, onValueChange = { adrenaDoseUgKgMin = it }, valueRange = 0.05f..1.0f)
            Surface(
                color = cardioColors.criticalContainer,
                border = BorderStroke(1.dp, cardioColors.critical.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "VITESSE PSE (10 mg / 50 mL) : ${String.format(Locale.US, "%.1f", adrenaMlPerHour)} mL/h",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = cardioColors.critical
                    )
                    Text(
                        "• Note ESC Choc Cardiogénique : L'association Noradrénaline + Dobutamine est préférée à l'Adrénaline seule en 1re intention (étude OptimaCC : moins d'acidose lactique, de tachycardie et de choc réfractaire).",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * MODULE SUPER-APP 2 : SIGNES CLINIQUES, AUSCULTATION DYNAMIQUE & SÉMIOLOGIE CARDIOVASCULAIRE
 * Chaque signe ou guide sémiologique s'ouvre dans sa propre fenêtre dédiée avec détails et références.
 */
@Composable
fun ClinicalSignsAndSemiologyView() {
    var activeSignId by remember { mutableStateOf<String?>(null) }
    val cardioColors = CardioTheme.colors
    val scheme = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = cardioColors.headerGradientStart),
            border = BorderStroke(1.dp, cardioColors.cardBorder)
        ) {
            Text(
                "🔍 Sémiologie & Signes Cliniques (8)",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
            )
        }

        // 1. Auscultation Dynamique des Souffles
        var selectedManeuver by remember { mutableIntStateOf(0) }
        ToggleableClinicalListCard(
            badge = "SIGNE 1 • AUSCULTATION DYNAMIQUE",
            title = "Manœuvres Auscultatoires : Valsalva, Squatting, Rivero-Carvallo & Handgrip",
            subtitle = "Diagnostic différentiel au stéthoscope : CMH obstructive vs RAo vs IM vs Prolapsus Mitral vs Souffles droits",
            liveMetricBadge = "4 Manœuvres Clés",
            isMetricAlert = false,
            accentColor = cardioColors.info,
            expanded = activeSignId == "SIGN_MURMURS",
            onToggle = { activeSignId = if (activeSignId == "SIGN_MURMURS") null else "SIGN_MURMURS" }
        ) {
            val maneuvers = listOf(
                "Valsalva / Orthostatisme (↓ Précharge VG)" to "• AUGMENTE le souffle de CMH Obstructive (rapproche le feuillet mitral antérieur du septum hypertrophié).\n• AVANCE le click et allonge le souffle du Prolapsus Valvulaire Mitral (PVM).\n• DIMINUE tous les autres souffles (Rétrécissement Aortique, IM, RM).",
                "Accroupissement / Squatting (↑ Précharge & Postcharge)" to "• DIMINUE nettement le souffle de CMH Obstructive (dilate la chambre de chasse du VG).\n• RETARDE le click du Prolapsus Mitral.\n• AUGMENTE les souffles de RAo, d'IM et d'IAo.",
                "Inspiration Profonde (Signe de Rivero-Carvallo)" to "• AUGMENTE la dépression intrathoracique et le retour veineux droit → AMPLIFIE tous les phénomènes droits (Souffle d'Insuffisance Tricuspide, RP, IP, galop B3/B4 droit).\n• Sensibilité 80%, Spécificité > 90% pour différencier IT vs IM.",
                "Effort Isométrique / Handgrip (↑ Postcharge VG)" to "• AUGMENTE les souffles régurgitants gauches (Insuffisance Mitrale, Insuffisance Aortique) et le souffle de CIV.\n• DIMINUE le souffle de CMH Obstructive et le souffle de Rétrécissement Aortique (gradient transvalvulaire réduit)."
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                maneuvers.forEachIndexed { idx, (mTitle, _) ->
                    FilterChip(
                        selected = selectedManeuver == idx,
                        onClick = { selectedManeuver = idx },
                        label = { Text(mTitle.substringBefore(" ("), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Surface(
                color = cardioColors.infoContainer,
                border = BorderStroke(1.dp, cardioColors.info.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(maneuvers[selectedManeuver].first, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = cardioColors.info)
                    Text(maneuvers[selectedManeuver].second, fontSize = 12.sp, color = scheme.onSurface, lineHeight = 17.sp)
                }
            }
        }

        // 2. Signe de Kussmaul & Pouls Paradoxal
        var sbpExpiration by remember { mutableStateOf("125") }
        var sbpInspiration by remember { mutableStateOf("106") }
        val pulsusParadoxus = (sbpExpiration.toIntOrNull() ?: 125) - (sbpInspiration.toIntOrNull() ?: 106)

        ToggleableClinicalListCard(
            badge = "SIGNE 2 • PÉRICARDE & VD",
            title = "Pouls Paradoxal (> 10 mmHg) & Signe de Kussmaul",
            subtitle = "Calculateur au tensiomètre manuel • Différenciation Tamponnade vs Péricardite Constrictive vs IDM du VD",
            liveMetricBadge = "ΔPAS = $pulsusParadoxus mmHg",
            isMetricAlert = pulsusParadoxus > 10,
            accentColor = cardioColors.critical,
            expanded = activeSignId == "SIGN_KUSSMAUL",
            onToggle = { activeSignId = if (activeSignId == "SIGN_KUSSMAUL") null else "SIGN_KUSSMAUL" }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sbpExpiration,
                    onValueChange = { sbpExpiration = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("PAS 1er bruit (Expiration)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = sbpInspiration,
                    onValueChange = { sbpInspiration = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("PAS tous bruits (Inspiration)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Surface(
                color = if (pulsusParadoxus > 10) cardioColors.criticalContainer else cardioColors.stableContainer,
                border = BorderStroke(1.dp, if (pulsusParadoxus > 10) cardioColors.critical.copy(alpha = 0.45f) else cardioColors.stable.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        if (pulsusParadoxus > 10) "⚠️ POULS PARADOXAL POSITIF ($pulsusParadoxus mmHg > 10 mmHg)"
                        else "Normal ($pulsusParadoxus mmHg ≤ 10 mmHg)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = if (pulsusParadoxus > 10) cardioColors.critical else cardioColors.stable
                    )
                    Text(
                        "• Pouls Paradoxal : présent dans 98% des Tamponnades cardiaques (faux négatifs possibles si IAo sévère, CIA ou HVG sévère).\n" +
                            "• Signe de Kussmaul (turgescence paradoxale des jugulaires à l'inspiration) : classique dans la Péricardite Constrictive, la Cardiomyopathie Restrictive et l'Infarctus du VD, mais ABSENT dans la Tamponnade pure !",
                        fontSize = 11.8.sp,
                        color = scheme.onSurface,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // 3. Pouls Veineux Jugulaire (PVJ) & Reflux Hépato-Jugulaire
        ToggleableClinicalListCard(
            badge = "SIGNE 3 • HÉMODYNAMIQUE VEINEUSE",
            title = "Analyse du Pouls Veineux Jugulaire (PVJ) : Ondes a, c, x, v, y",
            subtitle = "Ondes 'a' canon (BAV III / TV), Signe de Friedreich (descente 'y' abrupte), Signe de Lancisi (onde 'v' géante d'IT)",
            liveMetricBadge = "5 Profils PVJ",
            isMetricAlert = false,
            accentColor = cardioColors.info,
            expanded = activeSignId == "SIGN_JVP",
            onToggle = { activeSignId = if (activeSignId == "SIGN_JVP") null else "SIGN_JVP" }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("• Onde 'a' géante (présystolique) : Rétrécissement Tricuspide, HTAP sévère, Sténose Pulmonaire (contraction OD contre résistance).", fontSize = 12.sp)
                Text("• Onde 'a' Canon irrégulière : Dissociation auriculo-ventriculaire (BAV complet III, Tachycardie Ventriculaire) — l'OD se contracte contre une valve tricuspide fermée.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cardioColors.critical)
                Text("• Perte de l'onde 'a' : Fibrillation Atriale (ACFA).", fontSize = 12.sp)
                Text("• Onde 'v' systolique géante fusionnée (Signe de Lancisi) : Insuffisance Tricuspide sévère.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cardioColors.info)
                Text("• Descente 'y' profonde et abrupte (Signe de Friedreich) : Péricardite Constrictive (aspect en W avec descentes x et y profondes). À l'inverse, la descente 'y' est abolie dans la Tamponnade !", fontSize = 12.sp)
            }
        }

        // 4. Signes Périphériques d'Insuffisance Aortique Sévère
        ToggleableClinicalListCard(
            badge = "SIGNE 4 • ÉPONYMES VALVULAIRES",
            title = "Signes Périphériques d'Insuffisance Aortique Sévère (Hyperpulsatilité)",
            subtitle = "Pouls de Corrigan, Signe de Musset, Duroziez, Quincke, Hill, Pistol-shot de Traube & Roulement d'Austin-Flint",
            liveMetricBadge = "8 Signes IAo",
            isMetricAlert = false,
            accentColor = cardioColors.warning,
            expanded = activeSignId == "SIGN_AR_EPONYMS",
            onToggle = { activeSignId = if (activeSignId == "SIGN_AR_EPONYMS") null else "SIGN_AR_EPONYMS" }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("• Pouls de Corrigan (Water-hammer pulse) : Pouls artériel ample, bondissant et dépressible (élargissement de la différentielle PAS - PAD > 60-80 mmHg, PAD < 50 mmHg).", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("• Signe de De Musset : Hochements rythmiques systoliques de la tête.", fontSize = 12.sp)
                Text("• Pouls capillaire de Quincke : Alternance de rougeur systolique et pâleur diastolique du lit unguéal à la vitropression.", fontSize = 12.sp)
                Text("• Double souffle crural de Duroziez : Souffle systolique et diastolique à la compression stéthoscopique de l'artère fémorale.", fontSize = 12.sp)
                Text("• Signe de Hill : PAS poplitée supérieure de > 40-60 mmHg à la PAS humérale (corrélé à la sévérité de l'IAo).", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cardioColors.warning)
                Text("• Roulement télédiastolique d'Austin-Flint : Roulement apical fonctionnel lié au jet d'IAo refoulant la grande valve mitrale (sans claquement d'ouverture mitral, contrairement au RM organique).", fontSize = 12.sp)
            }
        }

        // 5. Stigmates d'Endocardite Infectieuse
        ToggleableClinicalListCard(
            badge = "SIGNE 5 • ENDOCARDITE INFECTIEUSE",
            title = "Stigmates Cutanés, Vasculaires & Immunologiques d'Endocardite (ESC 2023)",
            subtitle = "Faux panaris d'Osler, Placards de Janeway, Taches de Roth, Hémorragies sous-unguéales & Anévrisme mycotique",
            liveMetricBadge = "Critères Mineurs Duke",
            isMetricAlert = false,
            accentColor = scheme.primary,
            expanded = activeSignId == "SIGN_ENDOCARDITIS",
            onToggle = { activeSignId = if (activeSignId == "SIGN_ENDOCARDITIS") null else "SIGN_ENDOCARDITIS" }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("1) Phénomènes Immunologiques (Critère Mineur Duke) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = scheme.primary)
                Text("• Faux panaris d'Osler : Nodules pulpaires des doigts/orteils, rouges-violacés, DOULOUREUX et fugaces.\n• Taches de Roth au fond d'œil : Hémorragies rétiniennes ovalaires à centre pâle.\n• Glomérulonéphrite à complexes immuns et Facteur Rhumatoïde positif.", fontSize = 12.sp, lineHeight = 16.sp)
                HorizontalDivider(color = cardioColors.cardBorder)
                Text("2) Phénomènes Vasculaires / Emboliques (Critère Mineur Duke) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = cardioColors.critical)
                Text("• Lésions de Janeway : Macules ou placards érythémateux/hémorragiques palmaires ou plantaires, INDOLORES (micro-emboles septiques).\n• Hémorragies sous-unguéales en flammèches ('Splinter hemorrhages') proximales.\n• Purpura conjonctival, embolies artérielles systémiques/cérébrales, infarctus splénique/rénal, anévrisme mycotique.", fontSize = 12.sp, lineHeight = 16.sp)
            }
        }

        // 6. Bruits du Cœur Surajoutés : B3, B4, Clicks & Frottement
        ToggleableClinicalListCard(
            badge = "SIGNE 6 • PHONOMÉCANOGRAPHIE CLINIQUE",
            title = "Bruits du Cœur Surajoutés : Galops B3 / B4, Clicks, COM & Frottement Péricardique",
            subtitle = "Chronologie dans le cycle cardiaque, timbre, foyer d'auscultation et valeur pronostique",
            liveMetricBadge = "Cycle Cardiaque",
            isMetricAlert = false,
            accentColor = scheme.secondary,
            expanded = activeSignId == "SIGN_HEART_SOUNDS",
            onToggle = { activeSignId = if (activeSignId == "SIGN_HEART_SOUNDS") null else "SIGN_HEART_SOUNDS" }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("• Galop Proto-diastolique B3 (120–160 ms après B2, timbre sourd au pavillon en décubitus latéral gauche) : Traduit une décélération brutale de l'onde E lors du remplissage rapide dans un VG dilaté ou à PRVG très élevées (spécificité > 90% pour FEVG < 40% ou BNP élevé).", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("• Galop Télé-diastolique B4 (présystolique, disparaît en FA) : Contraction auriculaire vigoureuse contre un ventricule rigide peu compliant (HVG, CMH, cardiopathie ischémique aiguë, RAo).", fontSize = 12.sp)
                Text("• Claquement d'Ouverture Mitral (COM) : Bruit sec proto-diastolique au bord gauche du sternum ; plus l'intervalle B2–COM est court (< 80 ms), plus le Rétrécissement Mitral est serré (gradient OG-VG élevé).", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = scheme.secondary)
                Text("• Frottement Péricardique : Superficiel ('bruit de cuir neuf' ou 'pas dans la neige fraîche'), mésocardiaque, à 3 composantes (systolique, proto-diastolique, télé-diastolique), PERSISTANT EN APNÉE (contrairement au frottement pleural).", fontSize = 12.sp)
            }
        }

        // 7. Classification de Forrester, Stade SCAI Shock (A–E) & Score de Marbrures
        var mottlingScore by remember { mutableIntStateOf(0) }
        ToggleableClinicalListCard(
            badge = "SIGNE 7 • PERFUSION & CHOC CARDIO",
            title = "Profils Hémodynamiques de Forrester, Classification SCAI (A–E) & Score de Marbrures (0–5)",
            subtitle = "Évaluation clinique de l'hypoperfusion périphérique et de la congestion au lit du patient",
            liveMetricBadge = "Mottling $mottlingScore/5",
            isMetricAlert = mottlingScore >= 2,
            accentColor = scheme.primary,
            expanded = activeSignId == "SIGN_MOTTLING_SCAI",
            onToggle = { activeSignId = if (activeSignId == "SIGN_MOTTLING_SCAI") null else "SIGN_MOTTLING_SCAI" }
        ) {
            Text("Score de Marbrures Cutanées du Genou (Ait-Oufella et al., 0 à 5) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val labels = listOf(
                    0 to "0: Aucune",
                    1 to "1: Pièce (Rotule)",
                    2 to "2: ≤ Bord sup rotule",
                    3 to "3: Mi-cuisse",
                    4 to "4: Pli inguinal",
                    5 to "5: > Pli inguinal"
                )
                labels.forEach { (sc, lbl) ->
                    FilterChip(
                        selected = mottlingScore == sc,
                        onClick = { mottlingScore = sc },
                        label = { Text(lbl, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Text(
                "• Classification SCAI Shock : Stade A (À risque) • Stade B (Beginning : hypotension ou tachycardie sans hypoperfusion) • Stade C (Classic : hypoperfusion avec lactates > 2 mmol/L nécessitant inotrope/vasopresseur) • Stade D (Deteriorating : échec du 1er support) • Stade E (Extremis : ACR ou ECMO).",
                fontSize = 11.8.sp,
                color = scheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }

        // 8. Score EGSYS de Syncope Cardiogénique (Interactive Calculator)
        var egsysPalpitations by remember { mutableStateOf(false) } // +4
        var egsysAbnormalEcgOrHeartDisease by remember { mutableStateOf(true) } // +3
        var egsysDuringEffort by remember { mutableStateOf(false) } // +3
        var egsysSupine by remember { mutableStateOf(false) } // +2
        var egsysAutonomicProdromes by remember { mutableStateOf(false) } // -1
        var egsysPredisposingFactors by remember { mutableStateOf(false) } // -1
        val egsysTotal = (if (egsysPalpitations) 4 else 0) +
            (if (egsysAbnormalEcgOrHeartDisease) 3 else 0) +
            (if (egsysDuringEffort) 3 else 0) +
            (if (egsysSupine) 2 else 0) -
            (if (egsysAutonomicProdromes) 1 else 0) -
            (if (egsysPredisposingFactors) 1 else 0)

        ToggleableClinicalListCard(
            badge = "SIGNE 8 • SYNCOPE CARDIOGÉNIQUE (ESC)",
            title = "Score EGSYS (Evaluation of Guidelines in Syncope Study)",
            subtitle = "Calculateur de probabilité de syncope d'origine cardiaque (rythmique ou obstructive) et mortalité à 2 ans",
            liveMetricBadge = "EGSYS = $egsysTotal pts",
            isMetricAlert = egsysTotal >= 3,
            accentColor = cardioColors.info,
            expanded = activeSignId == "SIGN_EGSYS",
            onToggle = { activeSignId = if (activeSignId == "SIGN_EGSYS") null else "SIGN_EGSYS" }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = egsysPalpitations, onCheckedChange = { egsysPalpitations = it })
                    Text("Palpitations précédant immédiatement la syncope (+4 pts)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = egsysAbnormalEcgOrHeartDisease, onCheckedChange = { egsysAbnormalEcgOrHeartDisease = it })
                    Text("ECG anormal et/ou Cardiopathie structurelle connue (+3 pts)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = egsysDuringEffort, onCheckedChange = { egsysDuringEffort = it })
                    Text("Syncope survenant PENDANT l'effort (+3 pts)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = egsysSupine, onCheckedChange = { egsysSupine = it })
                    Text("Syncope survenant en position allongée / décubitus (+2 pts)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = egsysAutonomicProdromes, onCheckedChange = { egsysAutonomicProdromes = it })
                    Text("Prodromes neurovégétatifs (nausées, sueurs, voile visuel) (-1 pt)", fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = egsysPredisposingFactors, onCheckedChange = { egsysPredisposingFactors = it })
                    Text("Facteurs déclenchants vasovagaux (atmosphère chaude, orthostatisme prolongé, émotion/douleur) (-1 pt)", fontSize = 12.sp)
                }
            }
            Surface(
                color = if (egsysTotal >= 3) cardioColors.criticalContainer else cardioColors.stableContainer,
                border = BorderStroke(1.dp, if (egsysTotal >= 3) cardioColors.critical.copy(alpha = 0.45f) else cardioColors.stable.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (egsysTotal >= 3) "🚨 SCORE EGSYS = $egsysTotal (≥ 3) : HAUTE PROBABILITÉ DE SYNCOPE CARDIAQUE (Sensibilité 92%)"
                        else "Score EGSYS = $egsysTotal (< 3) : Faible probabilité de syncope cardiogénique (< 2%)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = if (egsysTotal >= 3) cardioColors.critical else cardioColors.stable
                    )
                    Text(
                        "• Si EGSYS ≥ 3 : Hospitalisation sous télémétrie/scope continu, ETT, Holter ECG / exploration électrophysiologique (EEP) ou moniteur cardiaque implantable selon recommandations ESC Syncope 2018.",
                        fontSize = 11.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
