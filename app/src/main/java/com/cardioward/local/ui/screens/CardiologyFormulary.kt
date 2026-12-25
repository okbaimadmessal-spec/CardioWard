package com.cardioward.local.ui.screens

import com.cardioward.local.data.local.entity.DrugClassCategory

data class CardiologyDrugPreset(
    val drugName: String,
    val category: DrugClassCategory,
    val routeType: String, // "IV / SC (Aigu)" or "Per Os (PO)"
    val defaultDoseAndRoute: String,
    val defaultInfusionMcgKgMin: Float? = null,
    val defaultLoopDoseMg: Float? = null,
    val clinicalNotes: String = ""
) {
    val doseAndRoute: String get() = defaultDoseAndRoute
    val defaultIvLoopMg: Float? get() = defaultLoopDoseMg
    val clinicalNote: String get() = clinicalNotes
}

object CardiologyFormulary {
    const val ROUTE_IV_SC = "IV / SC (Aigu)"
    const val ROUTE_PO = "Per Os (PO)"

    val presets: List<CardiologyDrugPreset> = listOf(
        // =========================================================================
        // 1. INOTROPES & VASOPRESSEURS IV (PSE — Pousse-Seringue Électrique)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Noradrénaline (Levophed) IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.05 – 0.5 µg/kg/min IVSE (PSE : 8 mg/48 mL = 0.16 mg/mL ou 16 mg/48 mL)",
            defaultInfusionMcgKgMin = 0.10f,
            clinicalNotes = "Vasopresseur de 1re intention (choc cardiogénique / septique). Cible PAM ≥ 65 mmHg. Voie centrale privilégiée."
        ),
        CardiologyDrugPreset(
            drugName = "Dobutamine (Dobutrex) IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "2.5 – 15 µg/kg/min IVSE (PSE : 250 mg dans 50 mL G5%/NaCl = 5 mg/mL)",
            defaultInfusionMcgKgMin = 5.0f,
            clinicalNotes = "Inotrope β1+ de 1re intention (bas débit cardiaque, profil froid). Surveiller FC, extrasystolie ventriculaire et K+."
        ),
        CardiologyDrugPreset(
            drugName = "Adrénaline (Épinéphrine) IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.05 – 0.5 µg/kg/min IVSE (PSE : 5 mg/50 mL = 0.1 mg/mL) | ACR : 1 mg IVD / 3–5 min",
            defaultInfusionMcgKgMin = 0.10f,
            clinicalNotes = "Choc réfractaire, choc anaphylactique ou post-ACR. Risque d'hyperlactatémie, tachyarythmie et ischémie mésentérique."
        ),
        CardiologyDrugPreset(
            drugName = "Milrinone (Corotrope) IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.25 – 0.75 µg/kg/min IVSE sans bolus (PSE : 10 mg dans 50 mL = 200 µg/mL)",
            defaultInfusionMcgKgMin = 0.375f,
            clinicalNotes = "Inodilatateur inhibiteur PDE3. Utile si patient sous bêta-bloquant ou HTAP/défaillance VD. Réduire de 50% si DFGe < 30."
        ),
        CardiologyDrugPreset(
            drugName = "Lévosimendan (Simdax) IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.05 – 0.2 µg/kg/min IVSE sur 24h sans bolus (12.5 mg dans 250 mL G5% = 50 µg/mL)",
            defaultInfusionMcgKgMin = 0.10f,
            clinicalNotes = "Sensibilisateur calcique (effet prolongé 7–10 jours via métabolite OR-1896). Éviter si PAS < 90 mmHg ; corriger K+ avant."
        ),
        CardiologyDrugPreset(
            drugName = "Isoprénaline (Isuprel) IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.5 – 10 µg/min (0.01 – 0.15 µg/kg/min) IVSE (PSE : 1 mg = 5 amp dans 50 mL G5% = 20 µg/mL)",
            defaultInfusionMcgKgMin = 0.03f,
            clinicalNotes = "BAV complet de haut degré en attente de sonde d'entraînement (SEES), Torsades de pointes bradycardie-dépendantes, orage de Brugada."
        ),
        CardiologyDrugPreset(
            drugName = "Dopamine IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "2 – 10 µg/kg/min IVSE (PSE : 200 mg dans 50 mL = 4 mg/mL)",
            defaultInfusionMcgKgMin = 5.0f,
            clinicalNotes = "Bradycardie symptomatique instable ou bas débit avec bradycardie."
        ),
        CardiologyDrugPreset(
            drugName = "Vasopressine (Empressin) IVSE",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.01 – 0.04 UI/min IVSE (PSE : 40 UI dans 40 mL NaCl 0.9% = 1 UI/mL)",
            clinicalNotes = "Vasopresseur pur épargnant le lit artériel pulmonaire (idéal en choc droit / défaillance VD ou vasoplégie post-CEC)."
        ),
        CardiologyDrugPreset(
            drugName = "Éphédrine IV Bolus",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "3 à 6 mg IVD bolus titré (ampoule 30 mg ramenée à 10 mL = 3 mg/mL)",
            clinicalNotes = "Sympathomimétique indirect pour hypotension aiguë transitoire per-procédure ou sédation."
        ),
        CardiologyDrugPreset(
            drugName = "Phényléphrine (Néosynéphrine) IV",
            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "50 à 100 µg IVD bolus titré ou PSE 0.1 – 1 µg/kg/min (dilution 50 µg/mL)",
            defaultInfusionMcgKgMin = 0.25f,
            clinicalNotes = "Agoniste α1 pur. Vasopresseur de choix en CMH obstructive (diminue le SAM et le gradient sous-aortique) ou RM serré."
        ),

        // =========================================================================
        // 2. VASODILATATEURS, DÉRIVÉS NITRÉS & ANTIHYPERTENSEURS IV (AIGU)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Dinitrate d'isosorbide (Risordan) IVSE",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "1 à 10 mg/h IVSE (PSE : 50 mg pur dans 50 mL = 1 mg/mL) — Bolus OAP : 1 à 2 mg IVD",
            clinicalNotes = "OAP hypertensif (PAS > 110 mmHg), SCA avec poussée hypertensive. Contre-indiqué si IDM VD, RAo serré ou prise de sildénafil."
        ),
        CardiologyDrugPreset(
            drugName = "Trinitrine (Nitronal) IVSE",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "1 à 10 mg/h (15 – 200 µg/min) IVSE (PSE : 50 mg/50 mL = 1 mg/mL)",
            clinicalNotes = "Diminue la précharge (et postcharge à forte dose). Titrer toutes les 5–10 min pour PAS > 100 mmHg."
        ),
        CardiologyDrugPreset(
            drugName = "Nitroprussiate de sodium (Nipride / Nitriate) IVSE",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.3 à 5 µg/kg/min IVSE à l'abri de la lumière (50 mg dans 50 mL G5% = 1 mg/mL)",
            defaultInfusionMcgKgMin = 0.5f,
            clinicalNotes = "Urgence hypertensive, dissection aortique (après β-bloquant), IAo/IM aiguë sévère ou RAo bas débit. Surveiller thiocyanates si >48h."
        ),
        CardiologyDrugPreset(
            drugName = "Nicardipine (Loxen) IVSE",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "1 à 10 mg/h IVSE (PSE : 50 mg pur dans 50 mL = 1 mg/mL) ; débuter à 2–4 mg/h",
            clinicalNotes = "Inhibiteur calcique dihydropyridinique IV de référence pour urgence hypertensive / dissection aortique. Risque de veinite (changer VVP)."
        ),
        CardiologyDrugPreset(
            drugName = "Urapidil (Eupressyl) IV / IVSE",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus 12.5 à 25 mg IV sur 2 min, puis entretien 5 à 40 mg/h IVSE (PSE : 100 mg/50 mL = 2 mg/mL)",
            clinicalNotes = "Alpha-1 bloquant périphérique et agoniste 5-HT1A central. Pas de tachycardie réflexe. Idéal en OAP hypertensif ou urgence HTA."
        ),
        CardiologyDrugPreset(
            drugName = "Labétalol (Trandate) IV / IVSE",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus 10 à 20 mg IV sur 2 min, puis 5 à 20 mg/h IVSE (PSE : 200 mg pur dans 40 mL = 5 mg/mL)",
            clinicalNotes = "Alpha et bêta-bloquant combiné. Traitement de 1re ligne en dissection aortique aiguë (cible FC < 60 bpm et PAS 100–120 mmHg) et pré-éclampsie."
        ),
        CardiologyDrugPreset(
            drugName = "Esmolol (Brevibloc) IVSE",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Charge 500 µg/kg sur 1 min, puis 50 à 200 µg/kg/min IVSE (2500 mg/250 mL = 10 mg/mL)",
            defaultInfusionMcgKgMin = 50f,
            clinicalNotes = "Bêta-1 bloquant ultra-court (demi-vie 9 min). Idéal en dissection aortique, orage rythmique, FA rapide ou statut hémodynamique précaire."
        ),
        CardiologyDrugPreset(
            drugName = "Landiolol (Rapibloc) IVSE",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "1 à 40 µg/kg/min IVSE (débuter à 1–5 µg/kg/min si dysfonction VG ; PSE 300 mg/50 mL = 6 mg/mL)",
            defaultInfusionMcgKgMin = 5.0f,
            clinicalNotes = "Bêta-1 bloquant ultra-sélectif (demi-vie 4 min) à très faible effet inotrope négatif. Contrôle de fréquence d'une FA rapide en secteur aigu."
        ),
        CardiologyDrugPreset(
            drugName = "Clévidipine (Cleviprex) IVSE",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Débuter à 1–2 mg/h IVSE, doubler toutes les 90 sec (entretien 4–6 mg/h, max 32 mg/h)",
            clinicalNotes = "Inhibiteur calcique artériolaire ultra-court (demi-vie 1 min, métabolisme par estérases plasmatiques). Émulsion lipidique."
        ),

        // =========================================================================
        // 3. ANTIARYTHMIQUES & BRADYCARDISANTS (IV & PER OS)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Amiodarone (Cordarone) IV",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Charge : 300 mg dans 250 mL G5% sur 30–60 min, puis 900 à 1200 mg/24h IVSE (exclusivement dans G5%)",
            clinicalNotes = "Antiarythmique Classe III (FA mal tolérée, TV/FV). Voie centrale recommandée (veinotoxique). Surveiller QTc, K+ et thyroïde."
        ),
        CardiologyDrugPreset(
            drugName = "Amiodarone (Cordarone) PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Charge : 200 mg ×3/j (3 cp/j) pendant 8–10j, puis entretien 200 mg ×1/j (1 cp/j)",
            clinicalNotes = "Maintien du rythme sinusal (FA, TV). Bilan TSH, transaminases, ECG (QTc) et radiographie pulmonaire tous les 6 mois. Réduire AVK/Digoxine."
        ),
        CardiologyDrugPreset(
            drugName = "Lidocaïne (Xylocaïne) IVSE",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus 1 à 1.5 mg/kg IV (75–100 mg), puis 1 à 4 mg/min IVSE (PSE : 1000 mg/50 mL = 20 mg/mL)",
            clinicalNotes = "Antiarythmique Classe Ib. TV/FV ischémique réfractaire ou orage rythmique. Réduire le débit de 50% si IC sévère ou insuffisance hépatique."
        ),
        CardiologyDrugPreset(
            drugName = "Adénosine (Krenosin) / ATP (Striadyne) IV Flash",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Krenosin : 6 mg IV flash + 20 mL NaCl (puis 12 mg, 18 mg) | Striadyne : 10 à 20 mg IV flash",
            clinicalNotes = "Réduction des tachycardies jonctionnelles (TRIN / TRAV) ou diagnostic de flutter. Contre-indiqué si asthme sévère ou FA pré-excitée (WPW)."
        ),
        CardiologyDrugPreset(
            drugName = "Sulfate de Magnésium (MgSO₄) IV",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "2 g IV sur 10–15 min (bolus en 1–2 min si Torsades de Pointes), puis 3 à 6 g/24h IVSE",
            clinicalNotes = "Traitement de 1re ligne des Torsades de Pointes (même si magnésémie normale) et co-traitement des arythmies ventriculaires / FA."
        ),
        CardiologyDrugPreset(
            drugName = "Atropine IV",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.5 à 1 mg IVD toutes les 3–5 min (dose totale max 3 mg)",
            clinicalNotes = "Bradycardie sinusale ou BAV nodal symptomatique. Inefficace (voire aggravant) dans les BAV infra-hissiens (Mobitz II / BAV 3 à QRS larges) et cœur transplanté."
        ),
        CardiologyDrugPreset(
            drugName = "Diltiazem (Tildiem) IV / PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "IV : 0.25 mg/kg sur 2 min, puis 5–15 mg/h IVSE | PO : Tildiem 60 mg ×3/j ou Mono-Tildiem LP 200–300 mg/j",
            clinicalNotes = "Inhibiteur calcique bradycardisant (FA/Flutter rapide, spasme coronaire). FORMELLEMENT CONTRE-INDIQUÉ si FEVG ≤ 40% ou BAV II/III."
        ),
        CardiologyDrugPreset(
            drugName = "Vérapamil (Isoptine) IV / PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "PO : Isoptine 40–120 mg ×3/j ou LP 240 mg ×1/j | IV : 5 à 10 mg IV lent sur 2–3 min",
            clinicalNotes = "Contrôle de fréquence FA, CMH obstructive (si intolérance aux β-bloquants), TV fasciculaire gauche de Belhassen. Contre-indiqué en IC à FEVG réduite."
        ),
        CardiologyDrugPreset(
            drugName = "Digoxine (Hémigoxine) IV / PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Charge IV : 0.25–0.5 mg puis 0.25 mg/6h (max 0.75–1 mg) | Entretien PO : 0.125 mg/j (ou 0.0625 mg/j si IRC/sujet âgé)",
            clinicalNotes = "Contrôle de la FC dans la FA rapide avec dysfonction VG. Cible digoxinémie : 0.5 – 0.9 ng/mL (< 1.2 ng/mL). Risque majeur de toxicité si hypokaliémie ou IRC."
        ),
        CardiologyDrugPreset(
            drugName = "Flécaïnide (Flécaïne) PO / IV",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Entretien : 100 à 200 mg/j PO (LP) | « Pill-in-the-pocket » : 200–300 mg PO | IV : 1.5–2 mg/kg sur 10–20 min",
            clinicalNotes = "Classe Ic. FORMELLEMENT CONTRE-INDIQUÉ si cardiopathie ischémique (ATCD d'IDM), FEVG réduite, HVG sévère (>15 mm) ou syndrome de Brugada."
        ),
        CardiologyDrugPreset(
            drugName = "Propafénone (Rythmol) PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "150 mg PO ×3/j (jusqu'à 300 mg ×2/j) | Dose de charge orale FA : 450–600 mg PO",
            clinicalNotes = "Classe Ic avec léger effet bêta-bloquant. Contre-indiqué sur cardiopathie structurelle ou coronarienne."
        ),
        CardiologyDrugPreset(
            drugName = "Sotalol (Sotalex) PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "80 mg PO ×2/j (titrer jusqu'à 160 mg ×2/j selon QTc et clairance rénale)",
            clinicalNotes = "Classe III + bêta-bloquant. Surveiller ECG (arrêter si QTc > 500 ms ou allongement > 60 ms), K+ > 4.0 mmol/L. Contre-indiqué si ClCr < 30 mL/min."
        ),
        CardiologyDrugPreset(
            drugName = "Nadolol (Corgard) PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "40 à 80 mg PO ×1/j (1 à 2.5 mg/kg/j dans les canalopathies)",
            clinicalNotes = "Bêta-bloquant non sélectif à longue durée d'action de 1re intention dans le Syndrome du QT Long (SQTL) et la TV Polymorphe Catécholergique (TVPC)."
        ),
        CardiologyDrugPreset(
            drugName = "Hydroquinidine (Sérécor) PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "300 mg PO ×2/j (1 à 2 gélules LP ×2/j)",
            clinicalNotes = "Classe Ia (bloqueur Ito). Traitement médical de référence des chocs appropriés récidivants / orage rythmique dans le Syndrome de Brugada et la FV idiopathique."
        ),
        CardiologyDrugPreset(
            drugName = "Mexilétine (Namuscla) PO",
            category = DrugClassCategory.ANTIARRHYTHMIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "167 à 200 mg PO ×3/j au cours des repas",
            clinicalNotes = "Classe Ib orale. TV récidivantes / orage rythmique en relais de la Xylocaïne IV ou Syndrome du QT Long de type 3 (LQT3)."
        ),

        // =========================================================================
        // 4. DIURÉTIQUES DE L'ANSE, THIAZIDIQUES & SÉQUENTIELS (IV & PO)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Furosémide (Lasilix) Bolus IV",
            category = DrugClassCategory.LOOP_DIURETIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "40 à 80 mg IVD (ou 1 à 2× la dose orale habituelle) toutes les 8 à 12h",
            defaultLoopDoseMg = 80f,
            clinicalNotes = "1re ligne de décongestion en ICA (ESC 2021/2023). Contrôler la natriurèse à H2 (cible > 50–70 mmol/L) ou la diurèse à H6 (> 100–150 mL/h) ; doubler la dose si insuffisant."
        ),
        CardiologyDrugPreset(
            drugName = "Furosémide (Lasilix) IVSE Continu",
            category = DrugClassCategory.LOOP_DIURETIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "100 à 500 mg/24h IVSE (PSE : 250 mg pur = 25 mL ou ramené à 50 mL = 5 mg/mL ; 4 à 20 mg/h)",
            defaultLoopDoseMg = 250f,
            clinicalNotes = "En cas de congestion réfractaire ou syndrome cardiorénal. Précéder d'un bolus IV de charge (40–80 mg). Protéger de la lumière."
        ),
        CardiologyDrugPreset(
            drugName = "Furosémide (Lasilix) PO (20 mg / 40 mg / Spécial 500 mg)",
            category = DrugClassCategory.LOOP_DIURETIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "20 à 80 mg PO ×1 à 2/j (Lasilix Spécial 500 mg : 1/4 à 2 cp/j si IRC sévère)",
            clinicalNotes = "Relais oral au moins 24h avant la sortie une fois l'euvolémie atteinte. Adapter à la dose minimale efficace."
        ),
        CardiologyDrugPreset(
            drugName = "Bumétanide (Burinex) IV / PO",
            category = DrugClassCategory.LOOP_DIURETIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "1 à 2 mg IV ou PO ×1 à 2/j (Équivalence : 1 mg Burinex ≈ 40 mg Lasilix)",
            defaultLoopDoseMg = 80f,
            clinicalNotes = "Biodisponibilité orale supérieure (>80% vs ~50% pour le furosémide), très utile en cas d'œdème digestif / congestion droite."
        ),
        CardiologyDrugPreset(
            drugName = "Torasémide PO",
            category = DrugClassCategory.LOOP_DIURETIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 à 20 mg PO ×1/j (Équivalence : 10–20 mg Torasémide ≈ 40 mg Lasilix)",
            clinicalNotes = "Demi-vie plus longue et absorption orale très stable."
        ),
        CardiologyDrugPreset(
            drugName = "Acétazolamide (Diamox) IV / PO (Protocole ADVOR)",
            category = DrugClassCategory.THIAZIDE_DIURETIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "500 mg IVD ×1/j pendant 3 jours en association au Furosémide IV (ou 250 mg PO ×1–2/j)",
            clinicalNotes = "Inhibiteur de l'anhydrase carbonique du tube proximal (essai ADVOR). Accélère la décongestion et corrige l'alcalose métabolique de contraction post-diurétiques."
        ),
        CardiologyDrugPreset(
            drugName = "Hydrochlorothiazide (Esidrex) PO",
            category = DrugClassCategory.THIAZIDE_DIURETIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "25 à 50 mg PO ×1/j (administrer 30 min avant le diurétique de l'anse)",
            clinicalNotes = "Blocage néphronique séquentiel (tube distal) en cas de résistance aux diurétiques de l'anse. Surveillance stricte Na+ et K+ (risque d'hypokaliémie/hyponatrémie)."
        ),
        CardiologyDrugPreset(
            drugName = "Indapamide (Fludex) PO",
            category = DrugClassCategory.THIAZIDE_DIURETIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "1.5 mg LP PO ×1/j le matin (ou 2.5 mg standard)",
            clinicalNotes = "Diurétique apparenté thiazidique pour HTA ou blocage séquentiel."
        ),
        CardiologyDrugPreset(
            drugName = "Métolazone PO",
            category = DrugClassCategory.THIAZIDE_DIURETIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "2.5 à 5 mg PO ×1/j (ou 3×/semaine) 30 min avant le Furosémide",
            clinicalNotes = "Thiazide-like très puissant restant efficace même si DFGe < 30 mL/min. Contrôler ionogramme quotidiennement."
        ),
        CardiologyDrugPreset(
            drugName = "Tolvaptan (Samsca) PO",
            category = DrugClassCategory.THIAZIDE_DIURETIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "15 mg PO ×1/j (titrer à 30–60 mg/j selon la natrémie)",
            clinicalNotes = "Antagoniste des récepteurs V2 de la vasopressine (aquarétique pur). Indiqué dans l'hyponatrémie de dilution résistante en IC sévère. Ne pas corriger Na+ > 8–10 mmol/L/24h."
        ),

        // =========================================================================
        // 5. ANTITHROMBOTIQUES : ANTIAGRÉGANTS, ANTICOAGULANTS & FIBRINOLYTIQUES
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Aspirine (Kardégic / Aspegic) IV / PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Charge SCA : 150–300 mg PO ou 250 mg IVD | Entretien : 75 mg PO ×1/j",
            clinicalNotes = "Antiagrégant plaquettaire (inhibiteur irréversible COX-1). Base de la DAPT post-SCA/stent."
        ),
        CardiologyDrugPreset(
            drugName = "Ticagrélor (Brilique) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Charge : 180 mg PO (2 cp), puis entretien 90 mg PO ×2/j (ou 60 mg ×2/j après 1 an post-IDM)",
            clinicalNotes = "Inhibiteur réversible P2Y12 puissant (SCA). Effet secondaire fréquent : dyspnée bénigne et pauses sinusales. Contre-indiqué si ATCD d'AVC hémorragique."
        ),
        CardiologyDrugPreset(
            drugName = "Prasugrel (Efient) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Charge : 60 mg PO (après anatomie coronaire connue), puis 10 mg PO ×1/j (5 mg/j si ≥75 ans ou <60 kg)",
            clinicalNotes = "Inhibiteur irréversible P2Y12 (recommandé en 1re intention par l'ESC dans le SCA ST- traité par angioplastie). Contre-indiqué si ATCD d'AVC ou AIT."
        ),
        CardiologyDrugPreset(
            drugName = "Clopidogrel (Plavix) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Charge : 300 à 600 mg PO, puis entretien 75 mg PO ×1/j",
            clinicalNotes = "Inhibiteur P2Y12 de choix en angioplastie programmée (SCC), chez le patient à haut risque hémorragique ou associé à un AOD (FA + Stent)."
        ),
        CardiologyDrugPreset(
            drugName = "Cangrélor (Kengrexal) IVSE",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus 30 µg/kg IV, puis 4 µg/kg/min IVSE pendant l'ATL (au moins 2h)",
            defaultInfusionMcgKgMin = 4.0f,
            clinicalNotes = "Inhibiteur P2Y12 IV direct ultra-rapide (demi-vie 3–6 min) en cas de choc cardiogénique, ACR, vomissements ou pont pré-chirurgical. Relais Ticagrélor pendant/à la fin ; Prasugrel/Clopidogrel à l'arrêt."
        ),
        CardiologyDrugPreset(
            drugName = "Tirofiban (Aggrastat) IVSE",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus 25 µg/kg IV en 3 min, puis 0.15 µg/kg/min IVSE pendant 12–18h (réduire de 50% si ClCr < 30)",
            defaultInfusionMcgKgMin = 0.15f,
            clinicalNotes = "Anti-GPIIb/IIIa de sauvetage (« bail-out » en salle de cathétérisme : thrombus massif, no-reflow). Contrôler les plaquettes à H6."
        ),
        CardiologyDrugPreset(
            drugName = "Eptifibatide (Integrilin) IVSE",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Double bolus 180 µg/kg à 10 min d'intervalle, puis 2.0 µg/kg/min IVSE (1.0 µg/kg/min si ClCr 30–50)",
            defaultInfusionMcgKgMin = 2.0f,
            clinicalNotes = "Anti-GPIIb/IIIa. Contre-indiqué si ClCr < 30 mL/min ou plaquettes < 100 G/L."
        ),
        CardiologyDrugPreset(
            drugName = "Héparine Non Fractionnée (HNF / Héparine Sodique) IVSE",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus 60–70 UI/kg IV (max 5000 UI), puis 12–15 UI/kg/h IVSE (PSE : 25 000 UI/50 mL = 500 UI/mL)",
            clinicalNotes = "Anticoagulant de choix si IRC sévère (ClCr < 30 mL/min), EP à haut risque, prothèse mécanique ou per-cathétérisme. Cible anti-Xa HNF : 0.3–0.7 UI/mL (TCA ratio 1.5–2.5)."
        ),
        CardiologyDrugPreset(
            drugName = "Calciparine (Héparine Calcique) SC",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Préventif : 5000 UI SC ×2/j | Curatif : 250 UI/kg SC toutes les 12h (adapté à l'anti-Xa / TCA à H6)",
            clinicalNotes = "Héparine non fractionnée sous-cutanée utile en insuffisance rénale sévère hors voie veineuse."
        ),
        CardiologyDrugPreset(
            drugName = "Énoxaparine (Lovenox) SC / IV",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Curatif : 100 UI/kg (1 mg/kg) SC ×2/j | Si ClCr 15–29 mL/min : 1 mg/kg SC ×1/j | Préventif : 4000 UI SC ×1/j",
            clinicalNotes = "HBPM de référence (SCA, FA, EP/TVP). Dans le STEMI : bolus 30 mg IV + 1 mg/kg SC (<75 ans) ; si ≥75 ans : pas de bolus IV et 0.75 mg/kg SC ×2/j."
        ),
        CardiologyDrugPreset(
            drugName = "Fondaparinux (Arixtra) SC",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "SCA ST- : 2.5 mg SC ×1/j | EP/TVP curatif : 7.5 mg SC ×1/j (5 mg si <50 kg ; 10 mg si >100 kg)",
            clinicalNotes = "Inhibiteur sélectif du facteur Xa (pas de TIH). En cas de coronarographie/ATL sous Fondaparinux, ajouter impérativement un bolus d'HNF (70–85 UI/kg IV) pour prévenir la thrombose de sonde."
        ),
        CardiologyDrugPreset(
            drugName = "Tinzaparine (Innohep) SC",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "175 UI/kg SC ×1/j en 1 seule injection quotidienne",
            clinicalNotes = "HBPM en prise unique journalière (TVP/EP, notamment MTEV associée au cancer). Utilisable avec prudence jusqu'à ClCr 20 mL/min."
        ),
        CardiologyDrugPreset(
            drugName = "Bivalirudine (Angiox) IV",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus 0.75 mg/kg IV, puis 1.75 mg/kg/h IVSE per-ATL et jusqu'à 4h post-ATL",
            clinicalNotes = "Inhibiteur direct de la thrombine. Alternative à l'HNF en angioplastie primaire ou en cas d'antécédent de Thrombopénie Induite par l'Héparine (TIH)."
        ),
        CardiologyDrugPreset(
            drugName = "Argatroban (Arganova) IVSE",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "0.5 à 2 µg/kg/min IVSE (débuter à 0.5 µg/kg/min en secteur aigu ou si insuffisance hépatique)",
            defaultInfusionMcgKgMin = 0.5f,
            clinicalNotes = "Anticoagulant de référence de la TIH de type II (élimination hépatique, pas d'adaptation rénale). Cible TCA : 1.5 à 3× le témoin."
        ),
        CardiologyDrugPreset(
            drugName = "Apixaban (Eliquis) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "FA : 5 mg PO ×2/j (2.5 mg ×2/j si ≥2 critères ABC : Âge ≥80 ans, Poids ≤60 kg, Créat ≥1.5 mg/dL [133 µmol/L]) | EP : 10 mg ×2/j (7j) puis 5 mg ×2/j",
            clinicalNotes = "AOD anti-Xa de 1re intention (meilleur profil de sécurité hémorragique digestive et chez le sujet âgé)."
        ),
        CardiologyDrugPreset(
            drugName = "Rivaroxaban (Xarelto) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "FA : 20 mg PO ×1/j au repas (15 mg ×1/j si ClCr 15–49 mL/min) | EP : 15 mg ×2/j (21j) puis 20 mg ×1/j | COMPASS (AOMI/Coro) : 2.5 mg ×2/j",
            clinicalNotes = "AOD anti-Xa en prise unique quotidienne (pour la FA) à prendre impérativement pendant le repas principal."
        ),
        CardiologyDrugPreset(
            drugName = "Dabigatran (Pradaxa) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "150 mg PO ×2/j (110 mg PO ×2/j si Âge ≥80 ans, ClCr 30–49 mL/min, Vérapamil associé ou haut risque hémorragique)",
            clinicalNotes = "AOD anti-IIa direct. Contre-indiqué si ClCr < 30 mL/min. Antidote spécifique immédiat disponible : Idarucizumab (Praxbind)."
        ),
        CardiologyDrugPreset(
            drugName = "Édoxaban (Lixiana) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "60 mg PO ×1/j (30 mg PO ×1/j si ClCr 15–50 mL/min, poids ≤60 kg ou ciclosporine/dronédarone)",
            clinicalNotes = "AOD anti-Xa en prise unique quotidienne."
        ),
        CardiologyDrugPreset(
            drugName = "Warfarine (Coumadine) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "2 à 10 mg PO ×1/j le soir adaptée à l'INR",
            clinicalNotes = "AVK de référence (prothèse valvulaire mécanique, RM rhumatismal modéré à sévère, SAPL, thrombus VG). Cible INR : 2.0–3.0 (FA, valve Ao mécanique bileaflet) ou 2.5–3.5 (valve mitrale mécanique)."
        ),
        CardiologyDrugPreset(
            drugName = "Fluindione (Previscan) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 à 30 mg PO ×1/j le soir adaptée à l'INR (1/2 à 1.5 cp de 20 mg)",
            clinicalNotes = "AVK à demi-vie intermédiaire (~31h). Mêmes cibles d'INR que la Warfarine."
        ),
        CardiologyDrugPreset(
            drugName = "Acénocoumarol (Sintrom / Minisintrom) PO",
            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "1 à 8 mg PO ×1/j adaptée à l'INR",
            clinicalNotes = "AVK à demi-vie courte (~8–11h)."
        ),
        CardiologyDrugPreset(
            drugName = "Altéplase (Actilyse) IV (Thrombolyse)",
            category = DrugClassCategory.THROMBOLYTIC_FIBRINOLYTIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "EP haut risque : 10 mg bolus IV en 2 min + 90 mg IVSE sur 2h (max 1.5 mg/kg si <65 kg) | STEMI : 15 mg bolus + 0.75 mg/kg/30 min + 0.5 mg/kg/60 min",
            clinicalNotes = "Fibrinolytique recombinant (rt-PA). Indiqué dans l'EP avec choc hémodynamique, le STEMI si délai d'ATL > 120 min, ou la thrombose obstructive de prothèse valvulaire (protocole lent : 25 mg sur 6h ou 25h sans bolus)."
        ),
        CardiologyDrugPreset(
            drugName = "Ténectéplase (Métalyse) IV Bolus",
            category = DrugClassCategory.THROMBOLYTIC_FIBRINOLYTIC,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Bolus IV unique en 10 sec adapté au poids : <60kg: 30mg | 60-69kg: 35mg | 70-79kg: 40mg | 80-89kg: 45mg | ≥90kg: 50mg (Demi-dose si ≥75 ans dans le STEMI)",
            clinicalNotes = "Thrombolytique fibrino-spécifique en bolus unique pour STEMI pré-hospitalier ou EP massive avec ACR."
        ),

        // =========================================================================
        // 6. ANTIDOTES & RÉVERSION D'URGENCE
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Sulfate de Protamine IV",
            category = DrugClassCategory.ANTIDOTE_REVERSAL,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "1000 UI (10 mg) neutralisent 1000 UI d'HNF administrées dans les 30 dernières min (max 50 mg en IV lent sur 10 min)",
            clinicalNotes = "Antidote de l'HNF (neutralisation complète) et partiel des HBPM (~60%). Injecter lentement (risque d'hypotension sévère, bradycardie ou bronchospasme)."
        ),
        CardiologyDrugPreset(
            drugName = "Idarucizumab (Praxbind) IV",
            category = DrugClassCategory.ANTIDOTE_REVERSAL,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "5 g IV (2 flacons de 2.5 g/50 mL en bolus ou perfusion de 5–10 min chacun)",
            clinicalNotes = "Anticorps monoclonal humanisé : réversion immédiate et spécifique du Dabigatran (Pradaxa) en cas d'hémorragie grave ou chirurgie urgente."
        ),
        CardiologyDrugPreset(
            drugName = "Andexanet alfa (Ondexxya) IV",
            category = DrugClassCategory.ANTIDOTE_REVERSAL,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Faible dose : Bolus 400 mg IV (30 mg/min) + 4 mg/min sur 120 min | Forte dose : Bolus 800 mg IV + 8 mg/min sur 120 min",
            clinicalNotes = "Antidote spécifique des anti-Xa (Apixaban, Rivaroxaban) en cas d'hémorragie mettant en jeu le pronostic vital."
        ),
        CardiologyDrugPreset(
            drugName = "Complexe Prothrombinique (PPSB / Kanokad / Octaplex) IV",
            category = DrugClassCategory.ANTIDOTE_REVERSAL,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Réversion AVK : 25 UI/kg d'équivalent Facteur IX IV (+ Vitamine K 10 mg IV) | Réversion AOD anti-Xa (si pas d'Andexanet) : 50 UI/kg IV",
            clinicalNotes = "Antagonisation urgente des AVK (INR cible < 1.5 en 15 min) ou des AOD en cas d'hémorragie grave."
        ),
        CardiologyDrugPreset(
            drugName = "Vitamine K1 (Phytoménadione) IV / PO",
            category = DrugClassCategory.ANTIDOTE_REVERSAL,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Surdosage AVK asymptomatique (INR > 6) : 1 à 2 mg PO | Hémorragie grave sous AVK : 10 mg IV lent (+ PPSB)",
            clinicalNotes = "Délai d'action de 4 à 6h en IV et 12 à 24h per os."
        ),
        CardiologyDrugPreset(
            drugName = "Fragments Fab Anti-Digoxine (DigiFab) IV",
            category = DrugClassCategory.ANTIDOTE_REVERSAL,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Intoxication aiguë grave : 1 à 2 flacons (40–80 mg) en titration ou dose neutralisante complète sur 30 min",
            clinicalNotes = "Indiqué si intoxication digitalique avec hyperkaliémie (>5.0 mmol/L), BAV de haut degré, TV/FV ou choc. Attention à l'hypokaliémie secondaire après neutralisation."
        ),

        // =========================================================================
        // 7. INSUFFISANCE CARDIAQUE : LES 4 PILIERS + MODULATEURS (IEC/ARA2/ARNI, BB, SGLT2i, ARM)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Sacubitril / Valsartan (Entresto) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 24/26 mg ou 49/51 mg PO ×2/j → Cible : 97/103 mg PO ×2/j",
            clinicalNotes = "ARNI (Pilier 1 de l'IC à FEVG réduite ≤ 40%). RESPECTER UN WASH-OUT STRICT DE 36 HEURES après la dernière prise d'IEC (risque d'angiœdème). Surveiller PAS, K+ et créatinine."
        ),
        CardiologyDrugPreset(
            drugName = "Ramipril (Triatec) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 1.25–2.5 mg PO ×1–2/j → Cible : 10 mg/j (ou 5 mg ×2/j)",
            clinicalNotes = "IEC de référence (IC à FEVG réduite, post-IDM, néphroprotection). Tolérer une hausse de créatinine jusqu'à +30% à l'introduction."
        ),
        CardiologyDrugPreset(
            drugName = "Périndopril (Coversyl) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 2.5 mg PO ×1/j → Cible : 5 à 10 mg PO ×1/j le matin",
            clinicalNotes = "IEC à longue durée d'action (coronaropathie stable EUROPA, HTA, IC)."
        ),
        CardiologyDrugPreset(
            drugName = "Énalapril (Renitec) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 2.5 mg PO ×2/j → Cible : 10 à 20 mg PO ×2/j",
            clinicalNotes = "IEC en 2 prises quotidiennes (essai CONSENSUS / SOLVD)."
        ),
        CardiologyDrugPreset(
            drugName = "Lisinopril (Zestril) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 2.5–5 mg PO ×1/j → Cible : 20 à 35 mg PO ×1/j",
            clinicalNotes = "IEC non-prodrogue (élimination rénale)."
        ),
        CardiologyDrugPreset(
            drugName = "Captopril (Lopril) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "6.25 mg PO test, puis 12.5 à 50 mg PO ×3/j",
            clinicalNotes = "IEC à demi-vie courte, très utile pour tester la tolérance tensionnelle en hospitalisation post-IDM ou en sevrage de vasodilatateurs IV."
        ),
        CardiologyDrugPreset(
            drugName = "Candésartan (Atacand) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 4–8 mg PO ×1/j → Cible : 32 mg PO ×1/j",
            clinicalNotes = "ARA2 de choix dans l'insuffisance cardiaque (programme CHARM) si intolérance aux IEC/Entresto."
        ),
        CardiologyDrugPreset(
            drugName = "Valsartan (Tareg) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 40 mg PO ×2/j → Cible : 160 mg PO ×2/j",
            clinicalNotes = "ARA2 validé en post-IDM (VALIANT) et dans l'IC (Val-HeFT)."
        ),
        CardiologyDrugPreset(
            drugName = "Losartan (Cozaar) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "50 à 150 mg PO ×1/j",
            clinicalNotes = "ARA2 avec effet uricosurique propre (intéressant si hyperuricémie/goutte) et utilisé dans le syndrome de Marfan."
        ),
        CardiologyDrugPreset(
            drugName = "Irbésartan (Aprovel) / Telmisartan (Micardis) PO",
            category = DrugClassCategory.RAAS_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Irbésartan : 150–300 mg PO ×1/j | Telmisartan : 40–80 mg PO ×1/j",
            clinicalNotes = "ARA2 indiqués dans l'HTA, l'HVG et la néphropathie diabétique."
        ),
        CardiologyDrugPreset(
            drugName = "Bisoprolol (Cardensiel / Détensiel) PO",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 1.25 mg PO ×1/j → Titrer par paliers jusqu'à la cible de 10 mg PO ×1/j",
            clinicalNotes = "Bêta-1 bloquant cardiosélectif (Pilier de l'IC à FEVG réduite, post-IDM et contrôle de FA). Introduire chez un patient euvolémique."
        ),
        CardiologyDrugPreset(
            drugName = "Carvédilol (Kredex) PO",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 3.125 mg PO ×2/j → Cible : 25 mg PO ×2/j (50 mg ×2/j si poids >85 kg)",
            clinicalNotes = "Bêta-bloquant non sélectif et alpha-1 bloquant vasodilatateur (essais COPERNICUS / CAPRICORN)."
        ),
        CardiologyDrugPreset(
            drugName = "Métoprolol Succinate LP (Seloken LP) PO",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 12.5–25 mg LP PO ×1/j → Cible : 200 mg LP PO ×1/j",
            clinicalNotes = "Bêta-1 bloquant validé dans l'IC à FEVG réduite (MERIT-HF)."
        ),
        CardiologyDrugPreset(
            drugName = "Nébivolol (Temerit) PO",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 1.25 mg PO ×1/j → Cible : 10 mg PO ×1/j",
            clinicalNotes = "Bêta-1 bloquant cardiosélectif donneur de NO vasodilatateur (validé chez le sujet ≥70 ans dans l'essai SENIORS)."
        ),
        CardiologyDrugPreset(
            drugName = "Aténolol (Ténormine) / Propranolol (Avlocardyl) / Acébutolol (Sectral) PO",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Aténolol : 50–100 mg/j | Propranolol : 40 mg ×2–3/j (ou LP 80–160 mg) | Acébutolol : 200 mg ×1–2/j",
            clinicalNotes = "Bêta-bloquants pour HTA, angor, hyperthyroïdie/orage thyroïdien (Propranolol) ou arythmies."
        ),
        CardiologyDrugPreset(
            drugName = "Dapagliflozine (Forxiga) PO",
            category = DrugClassCategory.SGLT2_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 mg PO ×1/j (sans besoin de titration)",
            clinicalNotes = "Inhibiteur SGLT2 (Pilier Classe I dans toute l'IC quelle que soit la FEVG — DAPA-HF & DELIVER — et dans l'IRC — DAPA-CKD). Peut être initié dès l'hospitalisation si DFGe ≥ 20 mL/min."
        ),
        CardiologyDrugPreset(
            drugName = "Empagliflozine (Jardiance) PO",
            category = DrugClassCategory.SGLT2_INHIBITOR,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 mg PO ×1/j (sans besoin de titration)",
            clinicalNotes = "Inhibiteur SGLT2 (Classe I dans l'ICrFEVG, l'ICmFEVG et l'ICpFEVG — EMPEROR-Reduced, EMPEROR-Preserved, EMPULSE — et l'IRC — EMPA-KIDNEY)."
        ),
        CardiologyDrugPreset(
            drugName = "Spironolactone (Aldactone) PO",
            category = DrugClassCategory.MRA,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 25 mg PO ×1/j (ou 12.5 mg/j si DFGe 30–50) → Cible : 25 à 50 mg PO ×1/j",
            clinicalNotes = "Antialdostérone (Pilier Classe I de l'IC à FEVG réduite et de l'HTA résistante). Contre-indiqué si K+ > 5.0 mmol/L ou DFGe < 30 mL/min."
        ),
        CardiologyDrugPreset(
            drugName = "Éplérénone (Inspra) PO",
            category = DrugClassCategory.MRA,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 25 mg PO ×1/j → Cible : 50 mg PO ×1/j",
            clinicalNotes = "ARM sélectif sans effets secondaires anti-androgéniques (pas de gynécomastie). Validé en post-IDM avec dysfonction VG (EPHESUS) et IC (EMPHASIS-HF)."
        ),
        CardiologyDrugPreset(
            drugName = "Potasssium Canrénoate (Soludactone) IV",
            category = DrugClassCategory.MRA,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "100 à 200 mg IV lent ×1 à 2/j",
            clinicalNotes = "Antialdostérone injectable utilisable en secteur aigu lorsque la voie orale est impossible."
        ),
        CardiologyDrugPreset(
            drugName = "Finérénone (Kerendia) PO",
            category = DrugClassCategory.MRA,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 mg ou 20 mg PO ×1/j selon DFGe et kaliémie",
            clinicalNotes = "ARM non stéroïdien réduisant les événements cardiovasculaires et rénaux dans la néphropathie diabétique (FIDELIO-DKD / FIGARO-DKD) et l'IC à FEVG > 40% (FINEARTS-HF)."
        ),
        CardiologyDrugPreset(
            drugName = "Ivabradine (Procoralan) PO",
            category = DrugClassCategory.BETA_BLOCKER,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "5 mg PO ×2/j au repas (titrer à 7.5 mg ×2/j ; débuter à 2.5 mg ×2/j si ≥75 ans)",
            clinicalNotes = "Inhibiteur sélectif du courant If du nœud sinusal. Indiqué en RYTHME SINUSAL strict avec FEVG ≤ 35% et FC ≥ 70 bpm malgré bêta-bloquant à dose maximale tolérée."
        ),
        CardiologyDrugPreset(
            drugName = "Vériciguat (Verquvo) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 2.5 mg PO ×1/j au repas → Doubler toutes les 2 sem jusqu'à 10 mg PO ×1/j",
            clinicalNotes = "Stimulateur de la guanylate cyclase soluble (sGC). Indiqué après décompensation récente d'une IC à FEVG réduite malgré quadrithérapie (essai VICTORIA)."
        ),

        // =========================================================================
        // 8. CARDIOMYOPATHIES SPÉCIFIQUES (CMH OBSTRUCTIVE & AMYLOSE ATTR)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Mavacamten (Camzyos) PO — CMH Obstructive",
            category = DrugClassCategory.CARDIOMYOPATHY_SPECIFIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 2.5 mg ou 5 mg PO ×1/j selon génotype CYP2C19 (titration guidée par l'ETT : 2.5 / 5 / 10 / 15 mg)",
            clinicalNotes = "Inhibiteur allostérique sélectif de la myosine cardiaque pour la CMH obstructive symptomatique. Surveillance ETT obligatoire à S4, S8, S12 ; interrompre temporairement si FEVG < 50%."
        ),
        CardiologyDrugPreset(
            drugName = "Tafamidis (Vyndaqel 61 mg) PO — Amylose Cardiaque ATTR",
            category = DrugClassCategory.CARDIOMYOPATHY_SPECIFIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "61 mg (1 capsule d'acide libre, équivalent à 80 mg de méglumine) PO ×1/j",
            clinicalNotes = "Stabilisateur spécifique du tétramère de transthyrétine dans la cardiomyopathie amyloïde à transthyrétine sauvage ou héréditaire (NYHA I–III, essai ATTR-ACT)."
        ),
        CardiologyDrugPreset(
            drugName = "Disopyramide (Rythmodan) PO — CMH Obstructive",
            category = DrugClassCategory.CARDIOMYOPATHY_SPECIFIC,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Rythmodan 100 mg ×3–4/j ou Rythmodan LP 250 mg PO ×2/j (en association à un bêta-bloquant)",
            clinicalNotes = "Antiarythmique Classe Ia à fort effet inotrope négatif réduisant le gradient sous-aortique dans la CMH obstructive. Surveiller QTc et effets anticholinergiques (rétention urinaire, glaucome)."
        ),

        // =========================================================================
        // 9. ANTI-ANGINEUX & INHIBITEURS CALCIQUES (PER OS)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Amlodipine (Amlor) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "5 mg à 10 mg PO ×1/j",
            clinicalNotes = "Inhibiteur calcique dihydropyridinique de 1re ligne (HTA, angor d'effort, angor spastique de Prinzmetal). Seul ICa utilisable sans surrisque en cas de dysfonction VG."
        ),
        CardiologyDrugPreset(
            drugName = "Lercanidipine (Lercan / Zanidip) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 mg à 20 mg PO ×1/j (15 min avant le repas)",
            clinicalNotes = "Inhibiteur calcique DHP très lipophile occasionnant moins d'œdèmes des membres inférieurs que l'amlodipine."
        ),
        CardiologyDrugPreset(
            drugName = "Nifédipine LP (Adalate LP / Chronadalate) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "30 mg à 60 mg LP PO ×1/j",
            clinicalNotes = "HTA, angor vasospastique et phénomène de Raynaud."
        ),
        CardiologyDrugPreset(
            drugName = "Trinitrine sublinguale (Natispray / Trinitrine Simple) & Patch (Nitriderm)",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Crise d'angor / OAP : 1 à 2 bouffées sublinguales (0.15–0.40 mg) assis | Patch : 5 à 15 mg/j (retirer la nuit 8h)",
            clinicalNotes = "Toujours ménager une fenêtre thérapeutique libre de dérivés nitrés de 8–10h/24h pour éviter le phénomène de tachyphylaxie."
        ),
        CardiologyDrugPreset(
            drugName = "Mononitrate / Dinitrate d'isosorbide (Monicor LP / Risordan) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Monicor LP : 20 à 60 mg PO ×1/j le matin | Risordan : 20 mg ×2–3/j (avec fenêtre nocturne)",
            clinicalNotes = "Prophylaxie de l'angor chronique ou association à l'Hydralazine dans l'IC à FEVG réduite."
        ),
        CardiologyDrugPreset(
            drugName = "Nicorandil (Ikorel) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 mg à 20 mg PO ×2/j",
            clinicalNotes = "Activateur des canaux potassiques et donneur de NO (angor stable ou microvasculaire). Attention au risque d'ulcérations cutanéo-muqueuses (buccales, digestives, périnéales)."
        ),
        CardiologyDrugPreset(
            drugName = "Ranolazine (Ranexa) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "375 mg PO ×2/j, titrer à 500 mg ×2/j puis 750 mg ×2/j",
            clinicalNotes = "Inhibiteur du courant sodique tardif (INaL). Anti-angineux de 2e ligne sans effet sur la FC ni sur la pression artérielle (idéal en angor microvasculaire ou hypotension). Surveiller QTc."
        ),
        CardiologyDrugPreset(
            drugName = "Trimétazidine (Vastarel) PO",
            category = DrugClassCategory.VASODILATOR_NITRATE,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "35 mg LM PO ×2/j aux repas (35 mg ×1/j si ClCr 30–60 mL/min)",
            clinicalNotes = "Modulateur métabolique myocardique (inhibiteur de la 3-KAT) sans effet hémodynamique. Contre-indiqué si maladie de Parkinson ou ClCr < 30 mL/min."
        ),

        // =========================================================================
        // 10. HYPOLIPÉMIANTS & PRÉVENTION CARDIOVASCULAIRE
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Atorvastatine (Tahor) PO",
            category = DrugClassCategory.STATIN_LIPID,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "40 mg à 80 mg PO ×1/j (Haute intensité d'emblée en SCA)",
            clinicalNotes = "Statine de haute intensité de 1re ligne (objectif ESC Très Haut Risque : LDL-c < 55 mg/dL [1.4 mmol/L] et baisse ≥50% ; Risque Extrême : < 40 mg/dL). Pas d'adaptation rénale."
        ),
        CardiologyDrugPreset(
            drugName = "Rosuvastatine (Crestor) PO",
            category = DrugClassCategory.STATIN_LIPID,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "20 mg à 40 mg PO ×1/j (max 10 mg/j si DFGe < 30 mL/min)",
            clinicalNotes = "Statine de haute intensité la plus puissante (~50–55% de baisse du LDL-c à 20–40 mg)."
        ),
        CardiologyDrugPreset(
            drugName = "Ézétimibe (Ezetrol) PO",
            category = DrugClassCategory.STATIN_LIPID,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "10 mg PO ×1/j (seul ou en combinaison fixe Liptruzet / Rosuvastatine-Ézétimibe)",
            clinicalNotes = "Inhibiteur de l'absorption intestinale du cholestérol (NPC1L1). Apporte -18 à -24% de baisse supplémentaire du LDL-c."
        ),
        CardiologyDrugPreset(
            drugName = "Acide Bempédoïque (Nilemdo / Nustendi) PO",
            category = DrugClassCategory.STATIN_LIPID,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "180 mg PO ×1/j (Nustendi = 180 mg Acide Bempédoïque + 10 mg Ézétimibe)",
            clinicalNotes = "Inhibiteur de l'ATP citrate lyase activé uniquement dans le foie (aucune myotoxicité musculaire). Idéal chez le patient intolérant aux statines (essai CLEAR Outcomes). Surveiller l'acide urique."
        ),
        CardiologyDrugPreset(
            drugName = "Évolocumab (Repatha) / Alirocumab (Praluent) SC — Anti-PCSK9",
            category = DrugClassCategory.STATIN_LIPID,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Repatha : 140 mg SC toutes les 2 sem (ou 420 mg/mois) | Praluent : 75–150 mg SC toutes les 2 sem (ou 300 mg/mois)",
            clinicalNotes = "Anticorps monoclonaux anti-PCSK9 abaissant le LDL-c de 60% supplémentaires (essais FOURIER & ODYSSEY Outcomes)."
        ),
        CardiologyDrugPreset(
            drugName = "Inclisiran (Leqvio) SC",
            category = DrugClassCategory.STATIN_LIPID,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "284 mg SC à J0, M3, puis tous les 6 mois",
            clinicalNotes = "ARN interférent (siRNA) ciblant la synthèse hépatique de PCSK9 (-50% de LDL-c avec 2 injections par an)."
        ),
        CardiologyDrugPreset(
            drugName = "Icosapent éthyl (Vazkepa) PO",
            category = DrugClassCategory.STATIN_LIPID,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "2 g PO ×2/j (2 capsules de 998 mg matin et soir aux repas = 4 g/j)",
            clinicalNotes = "EPA purifié à haute dose indiqué en prévention secondaire lorsque les triglycérides restent entre 150 et 499 mg/dL sous statine (essai REDUCE-IT)."
        ),

        // =========================================================================
        // 11. TRAITEMENTS SPÉCIFIQUES DE L'HTAP (HYPERTENSION ARTÉRIELLE PULMONAIRE)
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Sildénafil (Revatio) / Tadalafil (Adcirca) PO — iPDE5",
            category = DrugClassCategory.PULMONARY_HYPERTENSION,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Sildénafil : 20 mg PO ×3/j | Tadalafil : 20 à 40 mg PO ×1/j",
            clinicalNotes = "Inhibiteurs de la PDE5 pour l'HTAP pré-capillaire (Groupe 1). Association formellement contre-indiquée avec les dérivés nitrés et le Riociguat."
        ),
        CardiologyDrugPreset(
            drugName = "Macitentan (Opsumit) / Bosentan (Tracleer) / Ambrisentan (Volibris) PO — ARE",
            category = DrugClassCategory.PULMONARY_HYPERTENSION,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Macitentan : 10 mg PO ×1/j | Ambrisentan : 5–10 mg PO ×1/j | Bosentan : 62.5 mg puis 125 mg PO ×2/j",
            clinicalNotes = "Antagonistes des récepteurs de l'endothéline (souvent en bithérapie initiale ARE + iPDE5 dans l'HTAP Groupe 1). Tératogène ; surveiller Hb et bilan hépatique."
        ),
        CardiologyDrugPreset(
            drugName = "Riociguat (Adempas) PO",
            category = DrugClassCategory.PULMONARY_HYPERTENSION,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Débuter à 1 mg PO ×3/j, titrer de +0.5 mg toutes les 2 sem jusqu'à 2.5 mg PO ×3/j selon la PAS",
            clinicalNotes = "Stimulateur de la guanylate cyclase soluble de référence dans l'HTP Thromboembolique Chronique (HTP-TEC / Groupe 4) inopérable ou résiduelle."
        ),
        CardiologyDrugPreset(
            drugName = "Époprosténol (Flolan / Veletri) IVSE / Sélexipag (Uptravi) PO",
            category = DrugClassCategory.PULMONARY_HYPERTENSION,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Époprosténol : débuter à 2 ng/kg/min IVSE continu (titrer progressivement) | Sélexipag : 200 à 1600 µg PO ×2/j",
            clinicalNotes = "Voie de la prostacycline pour l'HTAP sévère (Classe III–IV OMS). NE JAMAIS INTERROMPRE BRUTALEMENT la pompe d'Époprosténol (demi-vie 3–5 min : risque d'arrêt cardiaque par rebond d'HTAP)."
        ),

        // =========================================================================
        // 12. PÉRICARDITE, ANTI-INFLAMMATOIRES & PROTECTION GASTRIQUE
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Colchicine (Colchimax) PO",
            category = DrugClassCategory.PERICARDITIS_ANTI_INFLAMMATORY,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "0.5 mg PO ×2/j si poids ≥70 kg | 0.5 mg PO ×1/j si poids <70 kg ou sujet âgé (3 mois pour 1er épisode, ≥6 mois si récidive)",
            clinicalNotes = "Pilier du traitement de la péricardite aiguë et du syndrome de Dressler (divise par 2 le taux de récidive). Contre-indiqué si DFGe < 30 mL/min ou association aux macrolides."
        ),
        CardiologyDrugPreset(
            drugName = "Aspirine Anti-Inflammatoire (Aspegic) / Ibuprofène PO",
            category = DrugClassCategory.PERICARDITIS_ANTI_INFLAMMATORY,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Aspirine : 750 à 1000 mg PO toutes les 8h (1–2 sem puis décroissance de 250–500 mg/1–2 sem) | Ibuprofène : 600 mg ×3/j",
            clinicalNotes = "Privilégier l'Aspirine à dose anti-inflammatoire (plutôt que les AINS) en cas de péricardite post-IDM. Toujours associer un IPP et attendre la normalisation de la CRP avant de décroître."
        ),
        CardiologyDrugPreset(
            drugName = "Anakinra (Kineret) SC — Péricardite Récidivante",
            category = DrugClassCategory.PERICARDITIS_ANTI_INFLAMMATORY,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "100 mg SC ×1/j (1 à 2 mg/kg/j jusqu'à 100 mg)",
            clinicalNotes = "Antagoniste des récepteurs de l'IL-1 (essai AIRTRIP). Traitement de référence des péricardites récidivantes résistantes à la colchicine et corticodépendantes."
        ),
        CardiologyDrugPreset(
            drugName = "Pantoprazole (Eupantol) / Ésoméprazole (Inexium) IV / PO",
            category = DrugClassCategory.PERICARDITIS_ANTI_INFLAMMATORY,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Pantoprazole 40 mg PO/IV ×1/j (Préféré avec le Clopidogrel car pas d'inhibition CYP2C19) | Inexium 20–40 mg/j",
            clinicalNotes = "Protection gastrique obligatoire sous DAPT, bithérapie/trithérapie antithrombotique, HAS-BLED ≥ 3 ou AINS/Aspirine à forte dose."
        ),

        // =========================================================================
        // 13. ÉLECTROLYTES, HYPERKALIÉMIE, FER IV & URGENCES MÉTABOLIQUES
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Chlorure de Calcium 10% / Gluconate de Calcium 10% IV",
            category = DrugClassCategory.ELECTROLYTE_METABOLIC_IRON,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Gluconate de Ca 10% : 10 à 20 mL (1–2 g) IV lent sur 5 min | Chlorure de Ca 10% : 10 mL (1 g) IV (voie centrale)",
            clinicalNotes = "Protection myocardique immédiate (stabilisation membranaire en 1–3 min, durée 30–60 min) en cas d'hyperkaliémie menaçante avec signes ECG ou d'intoxication aux inhibiteurs calciques."
        ),
        CardiologyDrugPreset(
            drugName = "Insuline Rapide (Actrapid) + Glucose G30% IV (Hyperkaliémie)",
            category = DrugClassCategory.ELECTROLYTE_METABOLIC_IRON,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "10 UI d'Insuline Rapide dans 100 mL de G30% (ou 250 mL G10%) en IV sur 15–30 min (+ aérosol Salbutamol 10–20 mg)",
            clinicalNotes = "Transfert intracellulaire du K+ (baisse de 0.6 à 1.0 mmol/L en 15–30 min pendant 4–6h). Contrôler la glycémie capillaire à H1 et H3."
        ),
        CardiologyDrugPreset(
            drugName = "Cyclosilicate de Zirconium Sodique (Lokelma) / Patiromer (Veltassa) PO",
            category = DrugClassCategory.ELECTROLYTE_METABOLIC_IRON,
            routeType = ROUTE_PO,
            defaultDoseAndRoute = "Lokelma : Charge 10 g PO ×3/j (24–48h) puis entretien 5–10 g ×1/j | Veltassa : 8.4 à 16.8 g PO ×1/j",
            clinicalNotes = "Chélateurs modernes du potassium digestif (délai 1h pour Lokelma). Permettent de maintenir les IEC/Entresto et les Antialdostérones (ARM) à dose cible dans l'IC."
        ),
        CardiologyDrugPreset(
            drugName = "Chlorure de Potassium (KCl) IVSE / Diffu-K PO",
            category = DrugClassCategory.ELECTROLYTE_METABOLIC_IRON,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "IVSE (VVC) : 1 à 2 g/h (13–26 mmol/h) sous scope | VVP : max 1 g/h dilué | PO : Diffu-K 600 mg (8 mmol) 2 à 6 gél/j",
            clinicalNotes = "En cardiologie aiguë (SCA, FA, TV, QT long), maintenir impérativement la kaliémie entre 4.0 et 5.0 mmol/L et la magnésémie > 2.0 mg/dL (> 0.85 mmol/L)."
        ),
        CardiologyDrugPreset(
            drugName = "Bicarbonate de Sodium 8.4% (Molaire) / 1.4% (Isotonique) IV",
            category = DrugClassCategory.ELECTROLYTE_METABOLIC_IRON,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "8.4% (1 mmol/mL) : 100 mL IV en cas d'effet stabilisant de membrane (QRS larges sous Flécaïne/Tricycliques/HyperK+) | 1.4% : 250–500 mL si acidose",
            clinicalNotes = "Antidote spécifique de l'effet stabilisant de membrane (bloc des canaux sodiques : élargissement du QRS sous antiarythmiques Ic, tricycliques, chloroquine)."
        ),
        CardiologyDrugPreset(
            drugName = "Carboxymaltose Ferrique (Ferinject) / Dérisomaltose (Monofer) IV",
            category = DrugClassCategory.ELECTROLYTE_METABOLIC_IRON,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "500 à 1000 mg de Fer IV dilués dans 100–250 mL NaCl 0.9% sur 15–30 min (dose selon Hb et poids ; contrôle à S6)",
            clinicalNotes = "Recommandation ESC Classe I dans l'IC symptomatique (FEVG ≤ 45%) avec carence martiale (Ferritine < 100 ng/mL, ou Ferritine 100–299 ng/mL avec CST < 20%) pour améliorer les symptômes et réduire les réhospitalisations (AFFIRM-AHF)."
        ),

        // =========================================================================
        // 14. ENDOCARDITE INFECTIEUSE (PROTOCOLES ESC IV) & SÉDATION / ANALGÉSIE IV
        // =========================================================================
        CardiologyDrugPreset(
            drugName = "Amoxicilline (Clamoxyl) IV — Endocardite",
            category = DrugClassCategory.ENDOCARDITIS_ANTIBIOTIC_SEDATION,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "12 g/24h IV (2 g toutes les 4h ou en IVSE continu après dose de charge de 2 g) pendant 4 à 6 semaines",
            clinicalNotes = "Antibiothérapie de référence des endocardites à Streptocoques oraux/digestifs et Entérocoques sensibles (+ Ceftriaxone 2 g ×2/j ou Gentamicine 3 mg/kg/j). Adapter au DFGe."
        ),
        CardiologyDrugPreset(
            drugName = "Céfazoline / Cloxacilline (Orbénine) IV — Endocardite Staphylocoque",
            category = DrugClassCategory.ENDOCARDITIS_ANTIBIOTIC_SEDATION,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Céfazoline : 6 à 8 g/24h IV (2 g / 8h ou IVSE) | Cloxacilline : 12 g/24h IV (2 g / 4h)",
            clinicalNotes = "1re intention des endocardites sur valve native à Staphylococcus aureus sensible à la méticilline (SASM)."
        ),
        CardiologyDrugPreset(
            drugName = "Vancomycine IVSE / Daptomycine (Cubicin) IV — Endocardite Valve Prothétique / SARM",
            category = DrugClassCategory.ENDOCARDITIS_ANTIBIOTIC_SEDATION,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Vancomycine : Charge 25–30 mg/kg sur 2h puis 30–40 mg/kg/j IVSE (Cible taux sérique 20–25 mg/L) | Daptomycine : 10 mg/kg/j IV",
            clinicalNotes = "Endocardite sur prothèse valvulaire (<12 mois post-op) ou SARM, associée à la Rifampicine (900–1200 mg/j à J3–J5) et à la Gentamicine (3 mg/kg/j pendant 2 sem)."
        ),
        CardiologyDrugPreset(
            drugName = "Ceftriaxone (Rocéphine) + Gentamicine IV",
            category = DrugClassCategory.ENDOCARDITIS_ANTIBIOTIC_SEDATION,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Ceftriaxone : 2 g IV ×1–2/j (4 g/j en bithérapie Amox-Ceftriaxone pour E. faecalis) | Gentamicine : 3 mg/kg IV ×1/j sur 30 min",
            clinicalNotes = "Surveiller le pic et surtout la résiduelle de Gentamicine (< 1 mg/L) et la fonction rénale."
        ),
        CardiologyDrugPreset(
            drugName = "Morphine IV Titrée / Dexmédétomidine (Dexdor) IVSE — Aigu",
            category = DrugClassCategory.ENDOCARDITIS_ANTIBIOTIC_SEDATION,
            routeType = ROUTE_IV_SC,
            defaultDoseAndRoute = "Morphine : Bolus 2 à 3 mg IV toutes les 5–10 min | Dexdor : 0.2 à 1.4 µg/kg/h IVSE (PSE 200 µg/50 mL = 4 µg/mL)",
            clinicalNotes = "Morphine : uniquement si douleur thoracique ischémique réfractaire aux nitrés (retarde l'absorption des anti-P2Y12 oraux ; éviter en OAP sans ventilation). Dexdor : sédation coopérative sous VNI/scope (surveiller bradycardie)."
        )
    )
}
