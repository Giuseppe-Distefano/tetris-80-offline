package com.tetris80.offline.ui.learning

import com.tetris80.offline.ui.i18n.AppLanguage
import java.util.Locale

data class StrategyLessonText(
    val title: String,
    val summary: String,
    val whyItWorks: String,
    val howToExecute: String,
    val proTip: String
)

data class LearningStrings(
    val buttonLabel: String,
    val screenTitle: String,
    val screenSubtitle: String,
    val difficultyFundamental: String,
    val difficultyIntermediate: String,
    val difficultyPro: String,
    val demoLabel: String,
    val playDesc: String,
    val pauseDesc: String,
    val replayDesc: String,
    val prevFrameDesc: String,
    val nextFrameDesc: String,
    val whyHeader: String,
    val howHeader: String,
    val tipHeader: String,
    val prevLesson: String,
    val nextLesson: String,
    val lessons: Map<StrategyId, StrategyLessonText>
) {
    fun difficultyLabel(difficulty: StrategyDifficulty): String = when (difficulty) {
        StrategyDifficulty.FUNDAMENTAL -> difficultyFundamental
        StrategyDifficulty.INTERMEDIATE -> difficultyIntermediate
        StrategyDifficulty.PRO -> difficultyPro
    }

    fun lessonFor(id: StrategyId): StrategyLessonText =
        lessons[id] ?: EnglishLearningStrings.lessons.getValue(id)
}

fun learningStringsFor(
    language: AppLanguage,
    deviceLocale: Locale = Locale.getDefault()
): LearningStrings = when (AppLanguage.resolveEffective(language, deviceLocale)) {
    AppLanguage.EN, AppLanguage.SYSTEM -> EnglishLearningStrings
    AppLanguage.IT -> ItalianLearningStrings
    AppLanguage.ES -> SpanishLearningStrings
    AppLanguage.FR -> FrenchLearningStrings
    AppLanguage.DE -> GermanLearningStrings
    AppLanguage.PT -> PortugueseLearningStrings
    AppLanguage.ZH -> ChineseLearningStrings
    AppLanguage.JA -> JapaneseLearningStrings
    AppLanguage.KO -> KoreanLearningStrings
    AppLanguage.AR -> ArabicLearningStrings
    AppLanguage.HI -> HindiLearningStrings
    AppLanguage.RU -> RussianLearningStrings
}

private val EnglishLearningStrings = LearningStrings(
    buttonLabel = "PRO LEARNING",
    screenTitle = "PRO LEARNING",
    screenSubtitle = "Master classic & competitive Tetris strategies",
    difficultyFundamental = "FUNDAMENTAL",
    difficultyIntermediate = "INTERMEDIATE",
    difficultyPro = "PRO",
    demoLabel = "ANIMATED DEMO",
    playDesc = "Play",
    pauseDesc = "Pause",
    replayDesc = "Replay",
    prevFrameDesc = "Previous step",
    nextFrameDesc = "Next step",
    whyHeader = "WHY IT WORKS",
    howHeader = "HOW TO EXECUTE",
    tipHeader = "PRO TIP",
    prevLesson = "Previous",
    nextLesson = "Next",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "Right-Well Tetris Stacking",
            summary = "Leave column 10 open to score 4-line Tetrises repeatedly.",
            whyItWorks = "A 4-line Tetris awards 1200 × (level + 1) points—7.5× more efficient per line than clearing 4 separate singles (4 × 40 = 160).",
            howToExecute = "Build a clean, flat 9-column stack on the left while keeping the rightmost column completely empty. When an I-piece arrives, drop it vertically into the well.",
            proTip = "Don't let the stack climb above row 12 without an I-piece in sight—burn 1–2 lines if you face a long drought."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "Flat Stacking & No Dependencies",
            summary = "Keep the top surface smooth so every piece has a home.",
            whyItWorks = "Jagged towers create deep 3+ cell gaps ('dependencies') that only an I, J, or L piece can fill, forcing you into holes when S, Z, or O pieces arrive.",
            howToExecute = "Place pieces horizontally to level out bumps. Aim to keep neighboring columns within 1–2 rows of height difference.",
            proTip = "Never place an S or Z piece in a way that creates a 2-wide cliff unless you already see the matching piece in Next 3."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "Controlled Skimming (Burning)",
            summary = "Clear 1–2 messy rows safely without plugging your Tetris well.",
            whyItWorks = "Waiting stubbornly for an I-piece on a messy stack causes top-outs. Skimming flattens your surface and buys survival time.",
            howToExecute = "Temporarily drop a J, L, or T piece into the top of the well to clear only the uneven top rows, leaving the lower well clean and open.",
            proTip = "Always make sure the piece you burn with leaves no overhang blocking the lower part of column 10."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "Tucks & Lock-Delay Slides",
            summary = "Slide a piece sideways under an overhang before it locks.",
            whyItWorks = "You have a 500 ms lock delay upon landing—and this app lets you slide horizontally during Soft Drop without lifting your finger!",
            howToExecute = "Soft-drop the piece down the shaft right next to an overhang. As soon as it reaches the target row, slide your finger sideways into the gap.",
            proTip = "Use gentle Soft Drop speed near the bottom so you never overshoot the row where the tuck opens."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "Next-3 Lookahead & Hold Synergy",
            summary = "Plan 3 pieces ahead and reserve key pieces in Hold.",
            whyItWorks = "Top players rarely react to just the current piece—reading the Next 3 queue plus Hold lets you avoid awkward S/Z traps and time Tetrises cleanly.",
            howToExecute = "If an I-piece arrives while your stack is only 3 rows high, tap HOLD to save it, finish the 4th row with the next piece, then swap I back in.",
            proTip = "Avoid holding O pieces; prefer storing an I-piece (for instant Tetrises) or a T-piece (for flexible parity fixes)."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "Downstacking & Digging Holes",
            summary = "Uncover accidental holes immediately instead of burying them.",
            whyItWorks = "Every extra row stacked above a covered hole makes it harder to recover and pushes you closer to Game Over.",
            howToExecute = "Stop building for Tetrises the moment a hole gets covered. Clear the rows directly above the hole first, keeping the column above it as low as possible.",
            proTip = "Place pieces away from the hole's column so that clearing just 1–2 lines opens the hole immediately."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "High-Speed Center-High Contour",
            summary = "Shape a gentle slope at levels 13–19+ so pieces reach the edges.",
            whyItWorks = "At 50–33 ms/row gravity, pieces spawn in the center and fall fast; high side walls block them from sliding all the way to columns 1 or 10.",
            howToExecute = "Keep the middle columns slightly higher than the outer edges (a gentle dome). Pieces can then glide downhill toward either side without snagging.",
            proTip = "Tap to rotate early while the piece is still high, then slide horizontally before it touches the center peak."
        )
    )
)

private val ItalianLearningStrings = LearningStrings(
    buttonLabel = "STRATEGIE PRO",
    screenTitle = "STRATEGIE PRO",
    screenSubtitle = "Impara le tecniche dei giocatori professionisti",
    difficultyFundamental = "BASE",
    difficultyIntermediate = "INTERMEDIO",
    difficultyPro = "PRO",
    demoLabel = "DEMO ANIMATA",
    playDesc = "Riproduci",
    pauseDesc = "Pausa",
    replayDesc = "Ripeti",
    prevFrameDesc = "Passo precedente",
    nextFrameDesc = "Passo successivo",
    whyHeader = "PERCHÉ FUNZIONA",
    howHeader = "COME ESEGUIRLA",
    tipHeader = "CONSIGLIO PRO",
    prevLesson = "Precedente",
    nextLesson = "Successiva",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "Pozzo Laterale (Tetris Ready)",
            summary = "Lascia libera la colonna 10 per fare Tetris da 4 righe in serie.",
            whyItWorks = "Un Tetris da 4 righe vale 1200 × (livello + 1) punti: è 7,5 volte più redditizio per riga rispetto a 4 singole separate (4 × 40 = 160).",
            howToExecute = "Costruisci una pila piatta sulle prime 9 colonne mantenendo vuota l'ultima a destra. Quando arriva il blocco I, fallo cadere in verticale nel pozzo.",
            proTip = "Non salire oltre metà griglia aspettando la barra I: se tarda ad arrivare, pulisci 1–2 righe per restare in sicurezza."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "Superficie Piatta e Zero Dipendenze",
            summary = "Mantieni il profilo uniforme per poter piazzare qualsiasi blocco.",
            whyItWorks = "Torri irregolari creano fessure profonde 3+ celle ('dipendenze') riempibili solo da I, J o L, costringendoti a creare buchi quando arrivano S, Z o O.",
            howToExecute = "Piazza i blocchi in orizzontale per livellare gli scalini, mantenendo un dislivello massimo di 1–2 righe tra colonne adiacenti.",
            proTip = "Evita di creare buchi larghi 2 e profondi 3 al centro, a meno che tu non veda già il blocco giusto nei Prossimi 3."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "Skimming (Pulizia Controllata)",
            summary = "Elimina 1–2 righe disordinate senza tappare il pozzo destro.",
            whyItWorks = "Aspettare ostinatamente una barra I su una pila alta porta al Game Over. Lo skimming abbassa e appiattisce la pila in sicurezza.",
            howToExecute = "Inserisci temporaneamente un blocco J, L o T nella parte alta del pozzo per eliminare solo le righe superiori irregolari, lasciando pulito il fondo.",
            proTip = "Controlla sempre che il pezzo usato per pulire non lasci sporgenze sopra la parte bassa della colonna 10."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "Incastri Laterali (Tuck & Slide)",
            summary = "Infila un blocco di lato sotto una sporgenza prima che si fissi.",
            whyItWorks = "Hai 500 ms di lock delay all'atterraggio e in questa app puoi scorrere a destra/sinistra durante il Soft Drop senza staccare il dito!",
            howToExecute = "Scendi con Soft Drop lungo il canale accanto alla sporgenza; appena il blocco raggiunge la riga del buco, scorri subito di lato per incastrarlo.",
            proTip = "Usa una velocità dolce di Soft Drop vicino al fondo per non superare la riga di ingresso dell'incastro."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "Sinergia Prossimi 3 + Hold",
            summary = "Pianifica 3 mosse in anticipo e tieni in Hold i pezzi chiave.",
            whyItWorks = "I professionisti non giocano solo sul pezzo attuale: leggere i Prossimi 3 insieme all'Hold evita trappole di S/Z e massimizza i Tetris.",
            howToExecute = "Se arriva una barra I quando hai solo 3 righe pronte, tocca HOLD per salvarla, completa la 4ª riga col pezzo successivo e poi richiamala.",
            proTip = "Evita di mettere un blocco O in Hold: conserva preferibilmente una I (per Tetris pronti) o una T (molto versatile)."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "Downstacking (Scavare i Buchi)",
            summary = "Riapri subito i buchi coperti invece di costruirci sopra.",
            whyItWorks = "Ogni riga accumulata sopra un buco coperto rende il recupero molto più difficile e ti avvicina al soffitto.",
            howToExecute = "Smetti temporaneamente di cercare Tetris appena copri un buco: elimina prima le righe esattamente sopra la colonna del buco per riaprirlo.",
            proTip = "Non impilare nuovi blocchi sopra la colonna del buco: tienila la più bassa possibile finché non si libera."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "Profilo a Cupola ad Alte Velocità",
            summary = "Ai livelli 13–19+ tieni il centro leggermente più alto dei bordi.",
            whyItWorks = "A 50–33 ms/riga i blocchi nascono al centro e cadono velocissimi: muri laterali alti impediscono di trascinarli fino ai bordi 1 e 10.",
            howToExecute = "Costruisci un leggero pendio dal centro verso i lati così i blocchi possono scivolare verso i bordi senza incastrarsi a metà strada.",
            proTip = "Ruota subito il blocco appena compare in alto e spostalo lateralmente prima che tocchi la cima centrale."
        )
    )
)

private val SpanishLearningStrings = LearningStrings(
    buttonLabel = "ACADEMIA PRO",
    screenTitle = "ACADEMIA PRO",
    screenSubtitle = "Domina las estrategias de jugadores profesionales",
    difficultyFundamental = "BÁSICO",
    difficultyIntermediate = "INTERMEDIO",
    difficultyPro = "PRO",
    demoLabel = "DEMO ANIMADA",
    playDesc = "Reproducir",
    pauseDesc = "Pausa",
    replayDesc = "Repetir",
    prevFrameDesc = "Paso anterior",
    nextFrameDesc = "Paso siguiente",
    whyHeader = "POR QUÉ FUNCIONA",
    howHeader = "CÓMO EJECUTARLA",
    tipHeader = "CONSEJO PRO",
    prevLesson = "Anterior",
    nextLesson = "Siguiente",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "Pozo Lateral (Tetris Ready)",
            summary = "Deja libre la columna 10 para encadenar Tetris de 4 líneas.",
            whyItWorks = "Un Tetris de 4 líneas da 1200 × (nivel + 1) puntos: 7,5× más eficiente por línea que cuatro líneas individuales.",
            howToExecute = "Apila de forma plana en las 9 columnas izquierdas manteniendo vacía la columna derecha para las piezas I verticales.",
            proTip = "Si la pieza I tarda en salir y la pila sube demasiado, limpia 1–2 líneas para mantener el control."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "Apilado Plano sin Dependencias",
            summary = "Mantén una superficie suave para encajar cualquier pieza.",
            whyItWorks = "Las torres irregulares crean huecos profundos que solo llenan I, J o L, obligándote a dejar agujeros con S, Z u O.",
            howToExecute = "Coloca las piezas en horizontal para nivelar escalones y limita el desnivel entre columnas vecinas a 1–2 filas.",
            proTip = "Evita crear pozos centrales de 3 filas de profundidad salvo que veas la pieza adecuada en Siguientes."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "Skimming (Limpieza Controlada)",
            summary = "Borra 1–2 filas irregulares sin tapar el pozo derecho.",
            whyItWorks = "Esperar una I sobre una pila alta y desordenada provoca Game Over. El skimming aplana la superficie con seguridad.",
            howToExecute = "Usa una J, L o T en la parte superior del pozo para limpiar solo las filas altas desiguales sin cubrir el fondo.",
            proTip = "Asegúrate de no dejar ningún saliente bloqueando la parte baja de la columna 10."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "Encajes Laterales (Tuck & Slide)",
            summary = "Desliza una pieza bajo un saliente antes de que se fije.",
            whyItWorks = "Tienes 500 ms de lock delay al aterrizar y puedes deslizar a los lados durante el Soft Drop sin levantar el dedo.",
            howToExecute = "Baja con Soft Drop junto al hueco y, al llegar a la fila exacta, desliza el dedo lateralmente para encajar la pieza.",
            proTip = "Usa un Soft Drop suave cerca del fondo para no pasarte de la fila del hueco."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "Visión Siguientes 3 + Hold",
            summary = "Planifica 3 piezas por adelantado y guarda piezas clave en Hold.",
            whyItWorks = "Leer la cola de 3 piezas junto con Hold evita trampas de S/Z y prepara Tetris limpios en el momento exacto.",
            howToExecute = "Si llega una I con solo 3 filas listas, guárdala en HOLD, completa la 4ª fila y luego recupérala para el Tetris.",
            proTip = "Evita guardar piezas O; prioriza guardar una I o una T versátil."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "Downstacking (Destapar Huecos)",
            summary = "Destapa los agujeros accidentales de inmediato en lugar de enterrarlos.",
            whyItWorks = "Cada fila encima de un agujero complica la recuperación y acerca la pila al techo.",
            howToExecute = "Deja de buscar Tetris temporalmente y limpia primero las filas situadas justo encima del hueco.",
            proTip = "Mantén despejada la columna sobre el agujero para abrirlo con solo 1–2 líneas."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "Perfil Piramidal a Alta Velocidad",
            summary = "En niveles 13–19+ mantén el centro algo más alto que los bordes.",
            whyItWorks = "Con gravedad de 50–33 ms/fila las piezas nacen en el centro; muros laterales altos impiden llevarlas a los extremos.",
            howToExecute = "Forma una suave pendiente desde el centro hacia ambos lados para que las piezas se deslicen sin atascarse.",
            proTip = "Rota la pieza nada más aparecer y muévela hacia el borde antes de tocar el centro."
        )
    )
)

private val FrenchLearningStrings = LearningStrings(
    buttonLabel = "STRATÉGIES PRO",
    screenTitle = "STRATÉGIES PRO",
    screenSubtitle = "Maîtrisez les techniques des joueurs professionnels",
    difficultyFundamental = "BASE",
    difficultyIntermediate = "INTERMÉDIAIRE",
    difficultyPro = "PRO",
    demoLabel = "DÉMO ANIMÉE",
    playDesc = "Lire",
    pauseDesc = "Pause",
    replayDesc = "Rejouer",
    prevFrameDesc = "Étape précédente",
    nextFrameDesc = "Étape suivante",
    whyHeader = "POURQUOI ÇA MARCHE",
    howHeader = "COMMENT FAIRE",
    tipHeader = "CONSEIL PRO",
    prevLesson = "Précédente",
    nextLesson = "Suivante",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "Puits Latéral (Tetris Ready)",
            summary = "Laissez la colonne 10 vide pour enchaîner les Tetris de 4 lignes.",
            whyItWorks = "Un Tetris rapporte 1200 × (niveau + 1) points, soit 7,5× plus par ligne que quatre lignes simples.",
            howToExecute = "Empilez à plat sur les 9 colonnes de gauche et gardez la colonne droite libre pour la barre I verticale.",
            proTip = "Ne montez pas trop haut sans barre I en vue : effacez 1–2 lignes si la pénurie dure."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "Empilement Plat sans Dépendances",
            summary = "Gardez une surface régulière pour accueillir chaque pièce.",
            whyItWorks = "Les creux profonds de 3+ cases créent des dépendances aux pièces I, J ou L et provoquent des trous.",
            howToExecute = "Posez les pièces à plat pour lisser les marches et limiter les écarts entre colonnes à 1–2 lignes.",
            proTip = "Évitez les puits au centre sauf si la pièce adaptée est déjà visible dans Suivantes."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "Skimming (Nettoyage Contrôlé)",
            summary = "Effacez 1–2 lignes irrégulières sans boucher le puits droit.",
            whyItWorks = "Attendre une barre I sur une pile haute mène au Game Over. Le skimming aplatit la pile en sécurité.",
            howToExecute = "Placez une pièce J, L ou T en haut du puits pour ne nettoyer que les lignes supérieures irrégulières.",
            proTip = "Veillez à ne laisser aucun surplomb au-dessus du bas de la colonne 10."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "Glissades Latérales (Tuck)",
            summary = "Glissez une pièce sous un surplomb avant son verrouillage.",
            whyItWorks = "Le délai de verrouillage de 500 ms et le Soft Drop combiné au glissement latéral permettent d'ajuster sans lever le doigt.",
            howToExecute = "Descendez en Soft Drop le long du conduit puis glissez latéralement dès que la pièce atteint la bonne ligne.",
            proTip = "Ralentissez le Soft Drop près du fond pour ne pas dépasser l'ouverture."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "Anticipation 3 Pièces + Hold",
            summary = "Anticipez 3 coups et réservez les pièces clés dans Hold.",
            whyItWorks = "Lire les 3 suivantes avec Hold évite les blocages S/Z et déclenche vos Tetris au moment idéal.",
            howToExecute = "Si une barre I arrive avec seulement 3 lignes prêtes, stockez-la dans HOLD, terminez la 4e ligne puis rappelez-la.",
            proTip = "Évitez de stocker les pièces O ; privilégiez une I ou une T polyvalente."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "Downstacking (Creuser les Trous)",
            summary = "Dégagez immédiatement les trous couverts au lieu d'empiler dessus.",
            whyItWorks = "Chaque ligne ajoutée au-dessus d'un trou complique la récupération et rapproche du sommet.",
            howToExecute = "Suspendez la recherche de Tetris et effacez en priorité les lignes situées juste au-dessus du trou.",
            proTip = "Gardez la colonne du trou la plus basse possible pour le rouvrir en 1–2 lignes."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "Profil Bombé à Haute Vitesse",
            summary = "Aux niveaux 13–19+, gardez le centre légèrement plus haut que les bords.",
            whyItWorks = "À 50–33 ms/ligne, les pièces apparaissent au centre : des bords trop hauts bloquent le déplacement latéral.",
            howToExecute = "Formez une pente douce du centre vers les côtés afin que les pièces glissent jusqu'aux colonnes 1 et 10.",
            proTip = "Pivotez tôt dès l'apparition puis glissez avant de toucher le sommet central."
        )
    )
)

private val GermanLearningStrings = LearningStrings(
    buttonLabel = "PRO-STRATEGIEN",
    screenTitle = "PRO-STRATEGIEN",
    screenSubtitle = "Lerne die Techniken der Tetris-Profis",
    difficultyFundamental = "BASIS",
    difficultyIntermediate = "FORTGESCHRITTEN",
    difficultyPro = "PRO",
    demoLabel = "ANIMIERTE DEMO",
    playDesc = "Abspielen",
    pauseDesc = "Pause",
    replayDesc = "Wiederholen",
    prevFrameDesc = "Vorheriger Schritt",
    nextFrameDesc = "Nächster Schritt",
    whyHeader = "WARUM ES FUNKTIONIERT",
    howHeader = "SO GEHT'S",
    tipHeader = "PROFI-TIPP",
    prevLesson = "Zurück",
    nextLesson = "Weiter",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "Rechter Schacht (Tetris Ready)",
            summary = "Halte Spalte 10 frei, um 4-Zeilen-Tetris am Stück zu erzielen.",
            whyItWorks = "Ein Tetris bringt 1200 × (Level + 1) Punkte—7,5× mehr pro Zeile als vier einzelne Zeilen.",
            howToExecute = "Baue links auf 9 Spalten flach auf und lasse die rechte Spalte komplett frei für senkrechte I-Steine.",
            proTip = "Baue ohne I-Stein nicht zu hoch—baue bei einer Durststrecke rechtzeitig 1–2 Zeilen ab."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "Flaches Stapeln ohne Abhängigkeiten",
            summary = "Halte die Oberfläche eben, damit jeder Stein passt.",
            whyItWorks = "Tiefe Lücken (3+ Zeilen) erfordern zwingend I, J oder L und erzwingen Löcher bei S, Z oder O.",
            howToExecute = "Lege Steine flach auf und begrenze Höhenunterschiede zwischen Nachbarspalten auf 1–2 Zeilen.",
            proTip = "Vermeide tiefe Mittelschächte, wenn der passende Stein nicht schon in den nächsten 3 sichtbar ist."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "Kontrolliertes Skimming",
            summary = "Entferne 1–2 unruhige Zeilen, ohne den Schacht zu verbauen.",
            whyItWorks = "Stures Warten auf einen I-Stein bei hohem Stapel führt zum Game Over. Skimming glättet den Stapel sicher.",
            howToExecute = "Nutze J, L oder T oben im Schacht, um nur die oberen unebenen Zeilen abzubauen.",
            proTip = "Achte darauf, keinen Überhang über dem unteren Teil von Spalte 10 zurückzulassen."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "Tucks & Lock-Delay-Slides",
            summary = "Schiebe Steine vor dem Einrasten seitlich unter Überhänge.",
            whyItWorks = "500 ms Lock Delay und seitliches Schieben während des Soft Drops funktionieren ohne Fingerabheben.",
            howToExecute = "Führe den Stein im Soft Drop neben den Überhang und schiebe ihn auf Zielhöhe direkt seitlich hinein.",
            proTip = "Nutze unten langsamen Soft Drop, um die Einschubzeile nicht zu verpassen."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "Next-3-Vorausschau + Hold",
            summary = "Plane 3 Züge voraus und sichere Schlüsselsteine in Hold.",
            whyItWorks = "Die Kombination aus Next 3 und Hold vermeidet S/Z-Fallen und sorgt für perfekte Tetris-Timings.",
            howToExecute = "Speichere einen zu frühen I-Stein in HOLD, schließe die 4. Zeile ab und hole ihn dann zurück.",
            proTip = "Halte möglichst keine O-Steine—bevorzuge I-Steine oder flexible T-Steine."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "Downstacking (Löcher freilegen)",
            summary = "Lege verdeckte Löcher sofort wieder frei, statt sie zuzubauen.",
            whyItWorks = "Jede zusätzliche Zeile über einem Loch erschwert die Rettung und bringt dich dem oberen Rand näher.",
            howToExecute = "Unterbrich das Tetris-Bauen und räume gezielt die Zeilen direkt über dem Loch ab.",
            proTip = "Halte die Spalte über dem Loch so niedrig wie möglich."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "Pyramiden-Kontur bei hohem Tempo",
            summary = "Halte ab Level 13–19+ die Mitte etwas höher als die Ränder.",
            whyItWorks = "Bei 50–33 ms/Zeile fallen Steine aus der Mitte extrem schnell; hohe Seitenwände blockieren den Weg nach außen.",
            howToExecute = "Forme ein sanftes Gefälle von der Mitte zu den Rändern, damit Steine sauber nach links und rechts gleiten.",
            proTip = "Drehe direkt nach dem Spawnen und schiebe sofort Richtung Zielrand."
        )
    )
)

private val PortugueseLearningStrings = LearningStrings(
    buttonLabel = "ESTRATÉGIAS PRO",
    screenTitle = "ESTRATÉGIAS PRO",
    screenSubtitle = "Aprenda as técnicas dos jogadores profissionais",
    difficultyFundamental = "BÁSICO",
    difficultyIntermediate = "INTERMEDIÁRIO",
    difficultyPro = "PRO",
    demoLabel = "DEMO ANIMADA",
    playDesc = "Reproduzir",
    pauseDesc = "Pausar",
    replayDesc = "Repetir",
    prevFrameDesc = "Passo anterior",
    nextFrameDesc = "Próximo passo",
    whyHeader = "POR QUE FUNCIONA",
    howHeader = "COMO EXECUTAR",
    tipHeader = "DICA PRO",
    prevLesson = "Anterior",
    nextLesson = "Próxima",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "Poço Lateral (Tetris Ready)",
            summary = "Deixe a coluna 10 aberta para encadear Tetris de 4 linhas.",
            whyItWorks = "Um Tetris rende 1200 × (nível + 1) pontos—7,5× mais por linha do que 4 linhas simples.",
            howToExecute = "Empilhe de forma plana nas 9 colunas à esquerda deixando a última coluna vazia para a peça I vertical.",
            proTip = "Se a peça I demorar e a pilha subir demais, limpe 1–2 linhas para manter margem de segurança."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "Empilhamento Plano",
            summary = "Mantenha o topo uniforme para qualquer peça encaixar bem.",
            whyItWorks = "Picos e vales fundos criam dependências de I, J ou L e geram buracos quando chegam S, Z ou O.",
            howToExecute = "Coloque peças na horizontal para nivelar degraus e mantenha a diferença entre colunas vizinhas em 1–2 linhas.",
            proTip = "Evite criar fendas centrais fundas sem já ver a peça certa nas Próximas 3."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "Skimming (Limpeza Controlada)",
            summary = "Elimine 1–2 linhas irregulares sem tampar o poço direito.",
            whyItWorks = "Esperar uma peça I com a pilha alta e bagunçada leva ao Game Over. O skimming nivela o topo com segurança.",
            howToExecute = "Use J, L ou T no topo do poço para limpar apenas as linhas irregulares superiores sem bloquear o fundo.",
            proTip = "Garanta que não fique nenhuma saliência cobrindo a parte baixa da coluna 10."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "Encaixes Laterais (Tuck)",
            summary = "Deslize a peça para o lado sob uma saliência antes de travar.",
            whyItWorks = "Você tem 500 ms de lock delay e pode deslizar lateralmente durante o Soft Drop sem tirar o dedo da tela.",
            howToExecute = "Desça em Soft Drop ao lado do espaço vazio e deslize para o lado assim que alinhar com a linha do buraco.",
            proTip = "Use Soft Drop suave perto do fundo para não passar da linha de entrada."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "Próximas 3 + Hold",
            summary = "Planeje 3 jogadas à frente e guarde peças-chave no Hold.",
            whyItWorks = "Ler as Próximas 3 junto com o Hold evita armadilhas de S/Z e garante Tetris no momento exato.",
            howToExecute = "Se uma peça I chegar com apenas 3 linhas prontas, toque em HOLD, complete a 4ª linha e traga a I de volta.",
            proTip = "Evite guardar peças O; prefira reservar uma I ou uma T versátil."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "Downstacking (Destampar Buracos)",
            summary = "Abra buracos cobertos imediatamente em vez de empilhar por cima.",
            whyItWorks = "Cada linha extra sobre um buraco dificulta a recuperação e aproxima a pilha do topo.",
            howToExecute = "Pause a busca por Tetris e limpe primeiro as linhas logo acima da coluna do buraco.",
            proTip = "Mantenha a coluna do buraco a mais baixa possível até liberá-lo."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "Contorno em Pirâmide (Alta Velocidade)",
            summary = "Nos níveis 13–19+, deixe o centro um pouco mais alto que as bordas.",
            whyItWorks = "A 50–33 ms/linha, peças surgem no centro e caem rápido; bordas altas impedem levá-las às colunas 1 e 10.",
            howToExecute = "Crie uma inclinação suave do centro para as laterais para deslizar peças até os cantos sem travar.",
            proTip = "Gire a peça logo no topo e mova para o lado antes de tocar o pico central."
        )
    )
)

private val ChineseLearningStrings = LearningStrings(
    buttonLabel = "高手攻略",
    screenTitle = "高手攻略",
    screenSubtitle = "掌握经典与竞技俄罗斯方块进阶技巧",
    difficultyFundamental = "基础",
    difficultyIntermediate = "进阶",
    difficultyPro = "高手",
    demoLabel = "动画演示",
    playDesc = "播放",
    pauseDesc = "暂停",
    replayDesc = "重播",
    prevFrameDesc = "上一步",
    nextFrameDesc = "下一步",
    whyHeader = "原理说明",
    howHeader = "操作方法",
    tipHeader = "高手提示",
    prevLesson = "上一课",
    nextLesson = "下一课",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "右侧留槽（四行消除）",
            summary = "空出最右侧第10列，连续用长条 I 完成四行消除。",
            whyItWorks = "四行消除可得 1200 × (等级+1) 分，单行得分效率是单行消除的 7.5 倍。",
            howToExecute = "在左侧 9 列平整堆叠，保持最右列完全畅通，等 I 条出现后竖直落入槽中。",
            proTip = "若久等 I 条导致堆叠过高，应及时消掉 1–2 行保命。"
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "平整堆叠与避免深坑",
            summary = "保持顶部轮廓平滑，让任何方块都有合适落点。",
            whyItWorks = "锯齿状堆叠会产生 3 格以上深槽，只依赖 I/J/L 填补，遇到 S/Z/O 极易被迫留洞。",
            howToExecute = "多平放方块削平落差，尽量让相邻列的高度差不超过 1–2 行。",
            proTip = "除非预览中已看到对应方块，否则避免在中间留下深坑。"
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "控行修整 (Skimming)",
            summary = "在不堵死右槽的前提下，安全消去 1–2 行杂乱顶部。",
            whyItWorks = "在凌乱的高堆上硬等 I 条容易封顶。控行修整可迅速拉平地形并降低高度。",
            howToExecute = "用 J、L 或 T 临时填入右槽顶部，仅消去上方凌乱行，保留下方右槽畅通。",
            proTip = "修整时确保不会在右槽上方留下遮挡底部的悬空块。"
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "侧滑卡位 (Tuck)",
            summary = "利用落地缓冲时间，将方块横向滑入悬空下方。",
            whyItWorks = "方块着陆后有 500 毫秒锁定缓冲，且本应用支持缓降时无需抬手直接左右滑动！",
            howToExecute = "沿缺口旁缓降，到达目标行时立刻向缺口方向横向滑动卡入。",
            proTip = "接近目标行时放慢缓降速度，避免滑过头。"
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "三块预览 + 暂存配合",
            summary = "提前规划 3 步，并将关键方块存入暂存区。",
            whyItWorks = "结合接下来 3 个方块与暂存区，可避开 S/Z 死局并精准把握四消时机。",
            howToExecute = "若只堆好 3 行时就来了 I 条，先点击暂存，用下一块补齐第 4 行再换回 I 条。",
            proTip = "尽量不要暂存 O 块，优先暂存 I 条或百搭的 T 块。"
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "挖洞降层 (Downstacking)",
            summary = "一旦误封空洞，优先向下清理而不是继续加高。",
            whyItWorks = "空洞上方每多盖一层，恢复难度就会成倍增加，极易触顶结束。",
            howToExecute = "暂停攒四消，集中消除空洞正上方的行，尽快重新打开空洞。",
            proTip = "尽量不要在空洞所在列继续堆高，保持该列最低。"
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "高速拱形轮廓",
            summary = "13–19+ 高速等级保持中间略高、两侧略低。",
            whyItWorks = "高速下落时方块从中间生成，两侧过高会挡住方块滑向最左或最右列。",
            howToExecute = "构建中间高、两边低的平缓斜坡，让方块顺坡滑到两侧边界。",
            proTip = "方块刚出现时就提前旋转，并在触碰中峰前迅速侧移。"
        )
    )
)

private val JapaneseLearningStrings = LearningStrings(
    buttonLabel = "上級テクニック",
    screenTitle = "上級テクニック",
    screenSubtitle = "プロプレイヤーの戦略と技術を学ぼう",
    difficultyFundamental = "基本",
    difficultyIntermediate = "中級",
    difficultyPro = "上級",
    demoLabel = "アニメ解説",
    playDesc = "再生",
    pauseDesc = "一時停止",
    replayDesc = "もう一度",
    prevFrameDesc = "前のステップ",
    nextFrameDesc = "次のステップ",
    whyHeader = "狙いと効果",
    howHeader = "やり方",
    tipHeader = "プロのコツ",
    prevLesson = "前へ",
    nextLesson = "次へ",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "右端あけ（テトリス積み）",
            summary = "右端の10列目を空けて4列消しを連続で狙う基本戦術。",
            whyItWorks = "テトリス（4列消し）は 1200 × (レベル+1) 点。1列消しを4回行うより7.5倍効率的です。",
            howToExecute = "左9列を平らに積み、右端の1列だけ空けておきます。Iミノが来たら縦に落として4列一気に消します。",
            proTip = "Iミノが来ないまま高くなりすぎたら、無理せず1〜2列消して高さを下げましょう。"
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "平らな積み方と依存回避",
            summary = "表面を平らに保ち、どのブロックでも置ける地形を作る。",
            whyItWorks = "段差が激しいとI・J・Lしか入らない深い溝ができ、S・Z・Oで穴を作らざるを得なくなります。",
            howToExecute = "ブロックは横向きに置いて凹凸をならし、隣り合う列の段差を1〜2段以内に保ちます。",
            proTip = "NEXT3に合うブロックが見えない限り、中央に深い溝を作らないようにしましょう。"
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "スキミング（安全な削り）",
            summary = "右端の溝を塞がずに、上の乱れた1〜2列だけ消して整える。",
            whyItWorks = "乱れた高積みでIミノを待ち続けるとゲームオーバーになりやすいため、安全に高さを下げます。",
            howToExecute = "J・L・Tなどを溝の上部だけに使って上の乱れた列を消し、下の溝は開けたままにします。",
            proTip = "削った後に右端の溝の上に屋根（フタ）が残らないよう注意しましょう。"
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "横入れ（タック＆スライド）",
            summary = "固定される前の猶予で、屋根の下に横から滑り込ませる。",
            whyItWorks = "着地後の500ms猶予と、ソフトドロップ中に指を離さず横移動できる操作を活かせます。",
            howToExecute = "横穴の隣の縦穴をソフトドロップで降り、目的の段に着いたらそのまま指を横に滑らせます。",
            proTip = "下段ではソフトドロップを弱めにして、入れたい段を通り過ぎないようにしましょう。"
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "NEXT3先読み＋ホールド連携",
            summary = "3手先を読み、重要なブロックをHOLDに温存する。",
            whyItWorks = "NEXT3とHOLDを組み合わせると、S/Zの詰まりを防ぎ、理想のタイミングでテトリスを決められます。",
            howToExecute = "3段しか積めていない時にIミノが来たらHOLDに入れ、次のブロックで4段目を完成させてから呼び出します。",
            proTip = "Oミノのホールドは避け、Iミノや柔軟なTミノをキープするのが基本です。"
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "掘り下げ（ダウンスタック）",
            summary = "穴を塞いでしまったら、上に積まずすぐ掘り開ける。",
            whyItWorks = "塞いだ穴の上に積むほど回復が難しくなり、窒息のリスクが急増します。",
            howToExecute = "テトリス狙いを一時中断し、穴の真上にある列を最優先で消して穴を露出させます。",
            proTip = "穴のある列の上には極力ブロックを置かず、低く保ちましょう。"
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "高速レベルの中央高め地形",
            summary = "レベル13〜19+では中央をやや高く、両端を低く保つ。",
            whyItWorks = "高速落下時は中央から出現するため、両端が高いと端に運ぶ途中で引っかかってしまいます。",
            howToExecute = "中央から左右に向かって緩やかな坂を作ることで、端までスムーズに滑らせられます。",
            proTip = "出現直後に早めに回転させ、中央の山に触れる前に横移動を始めましょう。"
        )
    )
)

private val KoreanLearningStrings = LearningStrings(
    buttonLabel = "프로 전략",
    screenTitle = "프로 전략",
    screenSubtitle = "프로 테트리스 플레이어의 핵심 기술을 배워보세요",
    difficultyFundamental = "기초",
    difficultyIntermediate = "중급",
    difficultyPro = "프로",
    demoLabel = "애니메이션 데모",
    playDesc = "재생",
    pauseDesc = "일시정지",
    replayDesc = "다시 보기",
    prevFrameDesc = "이전 단계",
    nextFrameDesc = "다음 단계",
    whyHeader = "효과 및 원리",
    howHeader = "실행 방법",
    tipHeader = "프로 팁",
    prevLesson = "이전",
    nextLesson = "다음",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "오른쪽 우물 (테트리스 쌓기)",
            summary = "10번째 열을 비워두고 I 블록으로 4줄 테트리스를 노립니다.",
            whyItWorks = "4줄 테트리스는 1200 × (레벨+1)점으로, 1줄씩 4번 지우는 것보다 7.5배 효율적입니다.",
            howToExecute = "왼쪽 9열을 평평하게 쌓고 오른쪽 끝 열만 비워둔 뒤, I 블록을 세로로 떨어뜨립니다.",
            proTip = "I 블록이 오래 안 나와 높이가 위험해지면 1~2줄을 먼저 지워 여유를 확보하세요."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "평탄한 쌓기와 의존도 줄이기",
            summary = "표면을 고르게 유지해 어떤 블록이 와도 쉽게 놓습니다.",
            whyItWorks = "깊은 틈(3칸 이상)은 I, J, L만 채울 수 있어 S, Z, O가 나오면 빈칸이 생기기 쉽습니다.",
            howToExecute = "블록을 가로로 눕혀 단차를 줄이고, 인접 열의 높이 차이를 1~2칸 이내로 유지하세요.",
            proTip = "다음 3개 블록에 맞는 조각이 없다면 가운데 깊은 홈을 만들지 마세요."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "스키밍 (안전한 줄 정리)",
            summary = "우물을 막지 않고 지저분한 위 1~2줄만 깔끔히 지웁니다.",
            whyItWorks = "높고 불규칙한 상태에서 I 블록만 기다리면 게임 오버 위험이 커집니다.",
            howToExecute = "J, L, T를 우물 위쪽에만 잠시 사용해 윗줄을 정리하고 아래 우물은 깨끗이 유지합니다.",
            proTip = "정리 후 10번째 열 아래를 덮는 지붕이 남지 않도록 주의하세요."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "측면 밀어 넣기 (턱 & 슬라이드)",
            summary = "고정되기 전 500ms 여유 동안 틈 아래로 옆으로 밀어 넣습니다.",
            whyItWorks = "소프트 드롭 중 손을 떼지 않고도 좌우로 이동할 수 있어 빈칸을 정교하게 채울 수 있습니다.",
            howToExecute = "틈 옆 통로로 소프트 드롭한 뒤 목표 줄에 닿는 순간 손가락을 옆으로 미세요.",
            proTip = "바닥 근처에서는 부드러운 속도로 내려 목표 줄을 지나치지 않게 조절하세요."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "다음 3개 미리보기 + 홀드",
            summary = "3수 앞을 보고 핵심 블록을 HOLD에 보관합니다.",
            whyItWorks = "다음 3개와 HOLD를 함께 활용하면 S/Z 함정을 피하고 정확한 타이밍에 테트리스를 터뜨립니다.",
            howToExecute = "3줄만 쌓였을 때 I 블록이 오면 HOLD에 넣고, 4번째 줄을 완성한 뒤 꺼내세요.",
            proTip = "O 블록보다는 I 블록이나 활용도 높은 T 블록을 보관하는 것이 유리합니다."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "다운스태킹 (구멍 파내기)",
            summary = "실수로 덮인 구멍 위에 더 쌓지 말고 즉시 열어줍니다.",
            whyItWorks = "구멍 위에 줄이 쌓일수록 복구가 어려워지고 천장에 가까워집니다.",
            howToExecute = "테트리스 노리기를 잠시 멈추고 구멍 바로 위 줄을 최우선으로 제거하세요.",
            proTip = "구멍이 있는 열 위에는 새 블록을 쌓지 말고 가장 낮게 유지하세요."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "고속 레벨 중앙 볼록 지형",
            summary = "레벨 13~19+에서는 가운데를 살짝 높고 양옆을 낮게 쌓습니다.",
            whyItWorks = "빠른 중력에서는 블록이 중앙에서 떨어지므로 양옆 벽이 높으면 끝 열까지 이동하기 어렵습니다.",
            howToExecute = "중앙에서 양쪽으로 완만한 경사를 만들어 블록이 끝까지 부드럽게 미끄러지게 하세요.",
            proTip = "블록이 나타나자마자 빠르게 회전시키고 중앙에 닿기 전에 옆으로 이동하세요."
        )
    )
)

private val ArabicLearningStrings = LearningStrings(
    buttonLabel = "استراتيجيات برو",
    screenTitle = "استراتيجيات برو",
    screenSubtitle = "تعلّم أساليب وتكتيكات محترفي تتريس",
    difficultyFundamental = "أساسي",
    difficultyIntermediate = "متوسط",
    difficultyPro = "محترف",
    demoLabel = "عرض متحرك",
    playDesc = "تشغيل",
    pauseDesc = "إيقاف مؤقت",
    replayDesc = "إعادة",
    prevFrameDesc = "الخطوة السابقة",
    nextFrameDesc = "الخطوة التالية",
    whyHeader = "لماذا تنجح",
    howHeader = "كيفية التنفيذ",
    tipHeader = "نصيحة محترف",
    prevLesson = "السابق",
    nextLesson = "التالي",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "البئر الجانبي (تتريس متكرر)",
            summary = "اترك العمود العاشر فارغاً لتحقيق تتريس من 4 صفوف باستمرار.",
            whyItWorks = "تتريس من 4 صفوف يمنح 1200 × (المستوى+1) نقطة، أي أكثر كفاءة بـ 7.5 مرة من إزالة صف واحد كل مرة.",
            howToExecute = "ابنِ قاعدة مسطحة على الأعمدة التسعة اليسرى واترك العمود الأيمن فارغاً تماماً لقطعة I العمودية.",
            proTip = "لا تدع التراكم يرتفع كثيراً بانتظار قطعة I؛ نظّف صفاً أو صفين عند الحاجة."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "التراص المسطح دون ثغرات عميقة",
            summary = "حافظ على سطح مستوٍ لتناسبه كل القطع القادمة.",
            whyItWorks = "الفجوات العميقة بعمق 3 خلايا لا تملؤها إلا I أو J أو L، مما يضطرك لترك ثقوب عند ظهور S أو Z أو O.",
            howToExecute = "ضع القطع أفقياً لتقليل الفروق بين الأعمدة المتجاورة إلى صف أو صفين فقط.",
            proTip = "تجنب إنشاء فجوات وسطية عميقة ما لم ترَ القطعة المناسبة في قائمة التالي."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "التنظيف المتحكم به (Skimming)",
            summary = "أزل صفاً أو صفين غير منتظمين دون سد البئر الأيمن.",
            whyItWorks = "الانتظار العنيد لقطعة I فوق سطح مرتفع يؤدي لانتهاء اللعبة؛ التنظيف يخفض الارتفاع بأمان.",
            howToExecute = "استخدم قطعة J أو L أو T في أعلى البئر لمسح الصفوف العليا فقط مع إبقاء الأسفل مفتوحاً.",
            proTip = "تأكد من عدم ترك أي بروز يغلق الجزء السفلي من العمود العاشر."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "الانزلاق الجانبي (Tuck)",
            summary = "أدخل القطعة جانبياً تحت بروز قبل تثبيتها.",
            whyItWorks = "لديك 500 مللي ثانية قبل التثبيت، ويمكنك التحريك جانبياً أثناء الهبوط السريع دون رفع إصبعك.",
            howToExecute = "اهبط بجانب الفتحة ثم حرّك إصبعك أفقياً فور وصول القطعة إلى صف الفجوة.",
            proTip = "خفّف سرعة الهبوط قرب القاع حتى لا تتجاوز الصف المطلوب."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "قراءة التالي 3 + الحفظ (Hold)",
            summary = "خطط لثلاث خطوات مسبقاً واحتفظ بالقطع المهمة في Hold.",
            whyItWorks = "الجمع بين رؤية القطع الثلاث التالية وخانة الحفظ يمنع الأخطاء ويهيّئك لتتريس مثالي.",
            howToExecute = "إذا وصلت قطعة I قبل اكتمال 4 صفوف، احفظها في HOLD وأكمل الصف الرابع ثم استدعها.",
            proTip = "تجنب حفظ قطعة O؛ يفضّل حفظ I أو T لمرونتها العالية."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "حفر الثقوب (Downstacking)",
            summary = "اكشف الثقوب المغطاة فوراً بدلاً من البناء فوقها.",
            whyItWorks = "كل صف إضافي فوق ثقب مغطى يصعّب التعافي ويقرّبك من السقف.",
            howToExecute = "أوقف البحث عن تتريس مؤقتاً وركّز على إزالة الصفوف التي تغطي الثقب مباشرة.",
            proTip = "أبقِ العمود فوق الثقب منخفضاً قدر الإمكان لفتحه بسرعة."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "الشكل الهرمي للسرعات العالية",
            summary = "في المستويات 13–19+ اجعل الوسط أعلى قليلاً من الأطراف.",
            whyItWorks = "مع الجاذبية السريعة تظهر القطع في الوسط؛ الأطراف المرتفعة تمنعها من الوصول للعمودين 1 و10.",
            howToExecute = "شكّل انحداراً لطيفاً من الوسط نحو الجانبين لتنزلق القطع بسهولة إلى الأطراف.",
            proTip = "دوّر القطعة فور ظهورها وحرّكها جانبياً قبل ملامسة القمة الوسطى."
        )
    )
)

private val HindiLearningStrings = LearningStrings(
    buttonLabel = "प्रो रणनीतियाँ",
    screenTitle = "प्रो रणनीतियाँ",
    screenSubtitle = "प्रोफेशनल टेट्रिस खिलाड़ियों की तकनीकें सीखें",
    difficultyFundamental = "बुनियादी",
    difficultyIntermediate = "मध्यम",
    difficultyPro = "प्रो",
    demoLabel = "एनिमेटेड डेमो",
    playDesc = "चलाएँ",
    pauseDesc = "रोकें",
    replayDesc = "दोहराएँ",
    prevFrameDesc = "पिछला चरण",
    nextFrameDesc = "अगला चरण",
    whyHeader = "यह क्यों काम करता है",
    howHeader = "कैसे करें",
    tipHeader = "प्रो टिप",
    prevLesson = "पिछला",
    nextLesson = "अगला",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "दायाँ कुआँ (टेट्रिस स्टैकिंग)",
            summary = "लगातार 4-लाइन टेट्रिस के लिए 10वाँ कॉलम खाली रखें।",
            whyItWorks = "4-लाइन टेट्रिस 1200 × (स्तर+1) अंक देता है—जो 4 अलग-अलग सिंगल लाइन से 7.5 गुना बेहतर है।",
            howToExecute = "बाएँ 9 कॉलम को समतल भरें और सबसे दाएँ कॉलम को सीधे I-ब्लॉक के लिए खुला रखें।",
            proTip = "यदि I-ब्लॉक देर से आए और ढेर ऊँचा हो जाए, तो सुरक्षित रहने के लिए 1–2 लाइनें साफ कर दें।"
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "समतल स्टैकिंग",
            summary = "ऊपरी सतह को समतल रखें ताकि हर ब्लॉक आसानी से फिट हो सके।",
            whyItWorks = "गहरे गड्ढे (3+ पंक्तियाँ) केवल I, J या L से भरते हैं, जिससे S, Z या O आने पर छेद बन जाते हैं।",
            howToExecute = "ब्लॉक को आड़ा रखकर ऊँचाई बराबर करें और पास के कॉलम में 1–2 पंक्तियों से अधिक अंतर न रखें।",
            proTip = "जब तक अगले 3 में सही ब्लॉक न दिखे, बीच में गहरा गड्ढा न बनाएँ।"
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "नियंत्रित स्किमिंग",
            summary = "दायाँ कुआँ बंद किए बिना ऊपर की 1–2 अव्यवस्थित लाइनें साफ करें।",
            whyItWorks = "अव्यवस्थित ऊँचे ढेर पर I-ब्लॉक का इंतज़ार करने से गेम ओवर हो सकता है।",
            howToExecute = "ऊपर की असमान पंक्तियाँ हटाने के लिए कुएँ के ऊपरी हिस्से में J, L या T का उपयोग करें।",
            proTip = "ध्यान रखें कि नीचे के 10वें कॉलम के ऊपर कोई अवरोध न छूटे।"
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "साइड टक और स्लाइड",
            summary = "लॉक होने से पहले ब्लॉक को किनारे से खाली जगह के नीचे खिसकाएँ।",
            whyItWorks = "उतरने पर 500 ms लॉक डिले मिलता है और आप सॉफ्ट ड्रॉप में उंगली उठाए बिना दाएँ-बाएँ खिसका सकते हैं।",
            howToExecute = "खाली जगह के बगल में सॉफ्ट ड्रॉप करें और सही पंक्ति पर पहुँचते ही उंगली को बगल में खिसका दें।",
            proTip = "नीचे की ओर धीमी सॉफ्ट ड्रॉप गति रखें ताकि सही पंक्ति न छूटे।"
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "अगले 3 + होल्ड तालमेल",
            summary = "3 चाल आगे सोचें और ज़रूरी ब्लॉक को होल्ड में सुरक्षित रखें।",
            whyItWorks = "अगले 3 ब्लॉक और होल्ड साथ देखने से S/Z की उलझन टलती है और सही समय पर टेट्रिस बनता है।",
            howToExecute = "यदि केवल 3 पंक्तियाँ तैयार होने पर I-ब्लॉक आए, तो उसे होल्ड करें, 4वीं पंक्ति पूरी करें फिर वापस लें।",
            proTip = "O-ब्लॉक होल्ड करने से बचें; I या बहुउपयोगी T-ब्लॉक सुरक्षित रखें।"
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "डाउनस्टैकिंग (छेद खोलना)",
            summary = "ढके हुए छेद के ऊपर और न बनाएँ, बल्कि उसे तुरंत खोलें।",
            whyItWorks = "ढके छेद के ऊपर हर नई पंक्ति खेल को कठिन बनाती है और छत के करीब ले जाती है।",
            howToExecute = "टेट्रिस का इंतज़ार रोकें और पहले छेद के ठीक ऊपर वाली पंक्तियाँ साफ करें।",
            proTip = "छेद वाले कॉलम को सबसे नीचा रखें ताकि 1–2 लाइनों में वह खुल जाए।"
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "तेज़ गति में पिरामिड आकार",
            summary = "स्तर 13–19+ पर बीच का हिस्सा किनारों से थोड़ा ऊँचा रखें।",
            whyItWorks = "तेज़ गुरुत्वाकर्षण में ब्लॉक बीच से गिरते हैं; ऊँचे किनारे उन्हें कोनों तक जाने से रोकते हैं।",
            howToExecute = "बीच से दोनों किनारों की ओर हल्की ढलान बनाएँ ताकि ब्लॉक आसानी से कोनों तक फिसल सकें।",
            proTip = "ब्लॉक आते ही ऊपर ही घुमा लें और बीच के शिखर को छूने से पहले किनारे खिसकाएँ।"
        )
    )
)

private val RussianLearningStrings = LearningStrings(
    buttonLabel = "ПРО-СТРАТЕГИИ",
    screenTitle = "ПРО-СТРАТЕГИИ",
    screenSubtitle = "Изучите приёмы профессиональных игроков в Тетрис",
    difficultyFundamental = "БАЗА",
    difficultyIntermediate = "СРЕДНИЙ",
    difficultyPro = "ПРО",
    demoLabel = "АНИМАЦИЯ",
    playDesc = "Воспроизвести",
    pauseDesc = "Пауза",
    replayDesc = "Повторить",
    prevFrameDesc = "Предыдущий шаг",
    nextFrameDesc = "Следующий шаг",
    whyHeader = "ПОЧЕМУ ЭТО РАБОТАЕТ",
    howHeader = "КАК ВЫПОЛНЯТЬ",
    tipHeader = "СОВЕТ ПРОФИ",
    prevLesson = "Назад",
    nextLesson = "Далее",
    lessons = mapOf(
        StrategyId.RIGHT_WELL to StrategyLessonText(
            title = "Правый колодец (Тетрис-стек)",
            summary = "Оставляйте 10-й столбец пустым для серии Тетрисов по 4 линии.",
            whyItWorks = "Тетрис из 4 линий даёт 1200 × (уровень + 1) очков—в 7,5 раза выгоднее за линию, чем одиночные сбросы.",
            howToExecute = "Стройте ровный стек на 9 левых столбцах, оставляя крайний правый столбец полностью свободным под вертикальную палку I.",
            proTip = "Если палка I долго не приходит и стек растёт, безопасно сожгите 1–2 линии."
        ),
        StrategyId.FLAT_STACKING to StrategyLessonText(
            title = "Ровный стек без зависимостей",
            summary = "Держите верхний контур плавным, чтобы любая фигура легко вставала.",
            whyItWorks = "Глубокие щели (3+ клетки) закрываются только I, J или L, из-за чего S, Z и O вынуждают делать дыры.",
            howToExecute = "Кладите фигуры горизонтально, выравнивая ступеньки и держа перепад соседних столбцов в пределах 1–2 рядов.",
            proTip = "Не создавайте глубоких ям в центре, если нужная фигура ещё не видна в очереди «Далее»."
        ),
        StrategyId.SKIMMING to StrategyLessonText(
            title = "Скимминг (контролируемый сброс)",
            summary = "Снимайте 1–2 неровных верхних ряда, не перекрывая правый колодец.",
            whyItWorks = "Упрямое ожидание палки I на высоком неровном стеке ведёт к проигрышу. Скимминг безопасно выравнивает поле.",
            howToExecute = "Временно опустите J, L или T в верхнюю часть колодца, чтобы убрать только неровные верхние ряды.",
            proTip = "Следите, чтобы после сжигания над нижней частью 10-го столбца не осталось козырька."
        ),
        StrategyId.TUCK_SLIDE to StrategyLessonText(
            title = "Боковой подкат (Tuck & Slide)",
            summary = "Задвигайте фигуру сбоку под козырёк до момента фиксации.",
            whyItWorks = "После касания у вас есть 500 мс lock delay, а в этом приложении можно сдвигать фигуру вбок во время Soft Drop, не отрывая палец!",
            howToExecute = "Опустите фигуру рядом с проёмом и на нужном ряду сразу сдвиньте палец вбок, чтобы завести её под выступ.",
            proTip = "У дна снижайте скорость Soft Drop, чтобы не проскочить нужный ряд."
        ),
        StrategyId.LOOKAHEAD_HOLD to StrategyLessonText(
            title = "Очередь из 3 фигур + Hold",
            summary = "Планируйте на 3 хода вперёд и храните ключевые фигуры в Hold.",
            whyItWorks = "Чтение 3 следующих фигур вместе с Hold избавляет от ловушек S/Z и позволяет точно таймить Тетрисы.",
            howToExecute = "Если палка I пришла, когда готовы только 3 ряда, сохраните её в HOLD, достройте 4-й ряд и верните её обратно.",
            proTip = "Старайтесь не держать в Hold квадрат O—лучше хранить I или универсальную T."
        ),
        StrategyId.DOWNSTACKING to StrategyLessonText(
            title = "Даунстекинг (раскопка дыр)",
            summary = "Сразу открывайте закрытые дыры вместо того, чтобы застраивать их сверху.",
            whyItWorks = "Каждый лишний ряд над дырой усложняет спасение и приближает стек к потолку.",
            howToExecute = "Временно прекратите копить на Тетрис и уберите ряды, лежащие прямо над дырой.",
            proTip = "Держите столбец над дырой максимально низким, чтобы вскрыть её за 1–2 линии."
        ),
        StrategyId.HIGH_SPEED_CONTOUR to StrategyLessonText(
            title = "Купольный контур на высоких скоростях",
            summary = "На уровнях 13–19+ держите центр чуть выше краёв.",
            whyItWorks = "При скорости 50–33 мс/ряд фигуры появляются в центре и быстро падают: высокие края мешают довести их до 1-го и 10-го столбцов.",
            howToExecute = "Сформируйте плавный скат от центра к бокам, чтобы фигуры свободно скользили к краям поля.",
            proTip = "Поворачивайте фигуру сразу после появления и смещайте к краю до касания центральной вершины."
        )
    )
)
