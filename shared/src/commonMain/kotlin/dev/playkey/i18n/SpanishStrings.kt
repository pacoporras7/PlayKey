package dev.playkey.i18n

import dev.playkey.engine.IslandItem
import dev.playkey.engine.Mission
import dev.playkey.engine.MissionKind
import dev.playkey.engine.Sticker
import dev.playkey.engine.Season
import kotlinx.datetime.LocalDate
import dev.playkey.engine.WeeklySummary
import dev.playkey.gate.GateMode
import dev.playkey.model.Hat
import dev.playkey.model.Skin
import dev.playkey.model.SuggestionKind
import dev.playkey.model.TextSize
import dev.playkey.model.ThemeMode
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import dev.playkey.model.Subject

object SpanishStrings : Strings {
    override val tagline = "Aprende un poco, juega mucho"

    override val welcomeTitle = "Bienvenido a PlayKey"
    override val welcomeBody = "Antes de jugar, tu hijo completa un reto corto que se adapta a su nivel. " +
        "Gana tiempo de juego por mejorar, no solo por acertar."
    override val languageLabel = "Idioma"
    override val childTitle = "¿Quién va a jugar?"
    override val childBody = "Las preguntas cambian según la edad y el curso. Puedes cambiarlos cuando quieras en la zona de padres."
    override val childSettingsBody = "Las preguntas cambian en cuanto cambias la edad o el curso. Al cambiar de curso, los niveles empiezan de nuevo."
    override val childSectionTitle = "Niño o niña"
    override fun years(age: Int) = "$age años"
    override fun curriculumTitle(grade: String) = "Qué practicará en $grade"
    override val readAloudTip = "En Infantil todavía están aprendiendo a leer: lee las preguntas en voz alta con tu hijo o hija."
    override val childNameLabel = "Nombre del niño o niña"
    override val childAgeLabel = "Edad"
    override val gradeLabel = "Curso"
    override fun gradeName(grade: Int) = if (grade == 0) "Infantil (5 años)" else "${grade}º de Primaria"
    override val next = "Siguiente"
    override val back = "Atrás"
    override val start = "Empezar"

    override fun hello(name: String) = "¡Hola, $name!"
    override val lockedTitle = "El tiempo de juego está bloqueado"
    override val lockedBody = "Completa un reto para desbloquear tus juegos."
    override val unlockedTitle = "¡Tiempo de juego desbloqueado!"
    override val unlockedBody = "Tiempo que te queda para jugar"
    override fun earnedToday(minutes: Int, cap: Int) = "Ganado hoy: $minutes de $cap min"
    override val chooseSubject = "Elige un reto"
    override fun subjectName(subject: Subject) = when (subject) {
        Subject.MATH -> "Matemáticas"
        Subject.LOGIC -> "Lógica"
        Subject.LANGUAGE -> "Lengua"
        Subject.SCIENCE -> "Ciencias"
    }
    override fun subjectDescription(subject: Subject) = when (subject) {
        Subject.MATH -> "Números y operaciones"
        Subject.LOGIC -> "Series y acertijos"
        Subject.LANGUAGE -> "Ortografía, palabras y gramática"
        Subject.SCIENCE -> "Naturaleza, cuerpo y espacio"
    }
    override val parentArea = "Padres"

    override fun questionOf(index: Int, total: Int) = "Pregunta $index de $total"
    override val check = "Comprobar"
    override val nextQuestion = "Siguiente"
    override val seeResults = "Ver resultados"
    override val hint = "Pista"
    override val correctTitles = listOf("¡Muy bien!", "¡Correcto!", "¡Genial!", "¡Lo has clavado!", "¡Fantástico!")
    override val wrongTitle = "Casi..."
    override fun correctAnswerWas(answer: String) = "La respuesta era $answer"
    override val typeAnswer = "Escribe tu respuesta"
    override val quit = "Salir"

    override val resultPassedTitle = "¡Reto completado!"
    override val resultFailedTitle = "¡Casi lo tienes!"
    override fun resultFailedBody(percent: Int) =
        "Necesitas un $percent% de aciertos para desbloquear el juego. Las siguientes preguntas se adaptarán para ayudarte."
    override fun correctCount(correct: Int, total: Int) = "$correct de $total correctas"
    override val baseMinutes = "Respuestas correctas"
    override val growthBonus = "Bonus por mejorar"
    override val growthExplained = "¡Minutos extra porque estás mejorando!"
    override val totalUnlocked = "Tiempo de juego desbloqueado"
    override val dailyCapReached = "Se ha alcanzado el límite de hoy."
    override fun levelChange(before: Double, after: Double) =
        "Nivel ${oneDecimal(before)} » ${oneDecimal(after)}"
    override val tryAgain = "Intentar otra vez"
    override val backHome = "Volver al inicio"
    override fun minutes(value: Int) = "$value min"

    override val progressTab = "Progreso"
    override val settingsTab = "Ajustes"
    override val exitParent = "Salir"
    override val minutesToday = "Minutos hoy"
    override val streak = "Días seguidos"
    override val sessionsThisWeek = "Retos (7 días)"
    override val lastSevenDays = "Aciertos, últimos 7 días"
    override val skillsTitle = "Habilidades"
    override val needsHelpTitle = "Necesita ayuda"
    override val strengthsTitle = "Puntos fuertes"
    override val mistakesTitle = "Detective de errores"
    override val mistakesBody = "Por qué ha fallado esta semana y cómo puedes ayudarle."
    override val noMistakes = "Esta semana no hay errores repetidos."
    override val notPractised = "Aún sin practicar"
    override fun skillName(skill: Skill) = when (skill) {
        Skill.NUMBERS -> "Números"
        Skill.ADDITION -> "Sumas"
        Skill.SUBTRACTION -> "Restas"
        Skill.MULTIPLICATION -> "Multiplicaciones"
        Skill.DIVISION -> "Divisiones"
        Skill.FRACTIONS -> "Fracciones"
        Skill.DECIMALS -> "Decimales"
        Skill.PERCENTAGES -> "Porcentajes"
        Skill.POWERS -> "Potencias y raíces"
        Skill.MEASUREMENT -> "Medidas, dinero y tiempo"
        Skill.GEOMETRY -> "Geometría"
        Skill.NUMBER_SEQUENCES -> "Series numéricas"
        Skill.LETTER_PATTERNS -> "Series de letras"
        Skill.COMPARISONS -> "Comparaciones"
        Skill.LETTERS_AND_SOUNDS -> "Letras y sonidos"
        Skill.SPELLING -> "Ortografía"
        Skill.VOCABULARY -> "Vocabulario"
        Skill.GRAMMAR -> "Gramática"
        Skill.READING -> "Comprensión lectora"
        Skill.NATURE -> "Naturaleza"
        Skill.HUMAN_BODY -> "Cuerpo humano"
        Skill.EARTH_AND_SPACE -> "La Tierra, el espacio y la energía"
        Skill.SOCIETY -> "Sociedad e historia"
    }
    override fun mistakeName(kind: MistakeKind) = when (kind) {
        MistakeKind.FORGOT_CARRY -> "Olvida \"llevarse una\""
        MistakeKind.BORROWING_ERROR -> "Restas llevando"
        MistakeKind.WRONG_OPERATION -> "Usa la operación equivocada"
        MistakeKind.OFF_BY_ONE -> "Se pasa o se queda en uno"
        MistakeKind.MULTIPLICATION_TABLE -> "Tablas de multiplicar poco seguras"
        MistakeKind.REMAINDER_IGNORED -> "Confunde divisor y cociente"
        MistakeKind.FRACTION_PARTS_CONFUSED -> "Confunde las partes de la fracción"
        MistakeKind.SIGN_CONFUSED -> "Confunde < y >"
        MistakeKind.DECIMAL_PLACE -> "Coloca mal la coma decimal"
        MistakeKind.PERCENT_CONFUSED -> "No entiende bien los porcentajes"
        MistakeKind.POWER_CONFUSED -> "Multiplica en vez de elevar"
        MistakeKind.UNIT_CONVERSION -> "Cambios de unidades"
        MistakeKind.AREA_PERIMETER_CONFUSED -> "Confunde área y perímetro"
        MistakeKind.PLACE_VALUE -> "Valor de posición (unidades, decenas, centenas)"
        MistakeKind.PATTERN_STEP -> "No encuentra la regla de la serie"
        MistakeKind.SPELLING_RULE -> "Reglas de ortografía"
        MistakeKind.WORD_MEANING -> "Significado de palabras"
        MistakeKind.GRAMMAR_RULE -> "Reglas de gramática"
        MistakeKind.READING_DETAIL -> "Lee deprisa y no vuelve al texto"
        MistakeKind.FACT_RECALL -> "Conceptos que repasar"
        MistakeKind.GUESSING -> "Probablemente adivina"
    }
    override fun mistakeTip(kind: MistakeKind) = when (kind) {
        MistakeKind.FORGOT_CARRY -> "Usad monedas: cambiad diez monedas de 1 céntimo por una de 10."
        MistakeKind.BORROWING_ERROR -> "Muéstrale que no se resta siempre la cifra grande menos la pequeña."
        MistakeKind.WRONG_OPERATION -> "Pídele que lea el signo en voz alta antes de resolver."
        MistakeKind.OFF_BY_ONE -> "¿Cuenta con los dedos? Probad con una recta numérica del 0 al 20."
        MistakeKind.MULTIPLICATION_TABLE -> "Cantad una tabla al día en el coche o jugad a las cartas con tablas."
        MistakeKind.REMAINDER_IGNORED -> "Repartid cosas de verdad: 12 caramelos entre 3 amigos."
        MistakeKind.FRACTION_PARTS_CONFUSED -> "Partid juntos una pizza o una tableta de chocolate en partes iguales."
        MistakeKind.SIGN_CONFUSED -> "La boca del cocodrilo siempre se come al número más grande."
        MistakeKind.DECIMAL_PLACE -> "Usad dinero: 2,50 € son 2 euros y 50 céntimos. Colocad las comas una debajo de otra."
        MistakeKind.PERCENT_CONFUSED -> "El 25 % es 25 de cada 100: practicad con precios y rebajas en las tiendas."
        MistakeKind.POWER_CONFUSED -> "5² es 5 × 5, no 5 × 2: dibujadlo como un cuadrado de puntos."
        MistakeKind.UNIT_CONVERSION -> "Medid cosas en casa con una cinta métrica, una báscula y una jarra."
        MistakeKind.AREA_PERIMETER_CONFUSED -> "El perímetro es la valla que rodea el campo; el área es la hierba de dentro."
        MistakeKind.PLACE_VALUE -> "Formad números con monedas o bloques: unidades, decenas, centenas."
        MistakeKind.PATTERN_STEP -> "Pregúntale: ¿qué cambia cada vez? Decid la serie en voz alta."
        MistakeKind.SPELLING_RULE -> "Leed juntos 10 minutos al día y buscad palabras difíciles."
        MistakeKind.WORD_MEANING -> "Jugad a \"dilo de otra manera\" con palabras del día a día."
        MistakeKind.GRAMMAR_RULE -> "Leed frases en voz alta: ¿suena bien?"
        MistakeKind.READING_DETAIL -> "Leed juntos un cuento y preguntad: ¿quién?, ¿dónde?, ¿por qué?"
        MistakeKind.FACT_RECALL -> "Ved juntos un documental corto sobre el tema."
        MistakeKind.GUESSING -> "Responde muy rápido o al azar: acompáñale durante un reto."
    }
    override fun times(count: Int) = if (count == 1) "1 vez" else "$count veces"
    override fun level(rating: Double) = "Nivel ${formatLevel(rating)}"

    override val exercisesPerSession = "Preguntas por reto"
    override val minutesPerCorrect = "Minutos por respuesta correcta"
    override val maxGrowthBonus = "Bonus máximo por mejorar (min)"
    override val dailyCap = "Límite diario (min)"
    override val passPercent = "Nota mínima para desbloquear (%)"
    override val subjectsTitle = "Asignaturas"
    override val deviceLockTitle = "Bloquear este dispositivo"
    override fun deviceLockBody(mode: GateMode) = when (mode) {
        GateMode.SYSTEM_WIDE ->
            "Con el tiempo de juego bloqueado, las apps que elijas (juegos, TikTok, Instagram...) se cierran y vuelve PlayKey. " +
                "Llamadas, mensajes y cámara siguen funcionando. Necesita el servicio de accesibilidad de PlayKey."
        GateMode.SCREEN_TIME ->
            "Con el tiempo de juego bloqueado, iOS tapa las apps y categorías que elijas (Juegos, Redes sociales, TikTok...) " +
                "con un aviso de PlayKey. Usa Tiempo de uso de Apple: primero da permiso y luego elige qué bloquear."
        GateMode.KIOSK_WINDOW ->
            "Mientras el tiempo de juego está bloqueado, PlayKey ocupa toda la pantalla y se queda encima de las demás ventanas."
        GateMode.IN_APP ->
            "Una página web no puede bloquear otras apps. Para bloquear juegos y redes sociales, " +
                "instala PlayKey en el móvil (Android o iPhone)."
    }
    override val deviceLockSwitch = "Activar bloqueo del dispositivo"
    override val chooseApps = "Elegir qué se bloquea"
    override val chooseAppsTitle = "Apps que se bloquean"
    override val chooseAppsBody = "Marcadas: se cierran mientras el tiempo de juego está bloqueado. Ya vienen marcados los juegos, las redes sociales y los vídeos."
    override val suggestedApp = "Recomendada"
    override fun appsBlocked(count: Int) = if (count == 1) "Se bloquea 1 app" else "Se bloquean $count apps o categorías"
    override val nothingBlocked = "Todavía no has elegido qué bloquear"
    override val save = "Guardar"
    override val grantPermission = "Abrir ajustes"
    override val permissionReady = "Permiso concedido"
    override val permissionMissing = "Falta el permiso"
    override val unlockFifteen = "Dar 15 min"
    override val lockNow = "Bloquear ya"
    override fun runningOn(platform: String) = "Funcionando en $platform"

    override val reviewBadge = "Repaso"
    override val targetedBadge = "Arreglando un fallo"
    override val lessonHeader = "Vamos a arreglar un fallo"
    override fun lessonPractice(count: Int) = "Ahora $count preguntas para practicarlo."
    override val lessonStart = "¡Entendido! A practicar"
    override val recoveredFeedback = "¡Has recuperado una pregunta que antes fallabas!"
    override fun fixedFeedback(mistake: String) = "¡Fallo arreglado: $mistake!"
    override val reviewBonus = "Fallos antiguos recuperados"
    override val fixBonus = "Fallo arreglado"
    override fun fixInProgress(streak: Int, needed: Int) = "Practicando: $streak de $needed aciertos seguidos"
    override fun fixedOn(day: Int, month: Int) = "Arreglado el $day/$month"
    override val fixedTitle = "Fallos arreglados"
    override val fixedBody = "PlayKey explicó estos fallos con una mini-lección y comprobó que ya no los comete."
    override fun reviewsPending(count: Int) =
        if (count == 1) "1 pregunta fallada pendiente de repaso (a los 1, 3 y 7 días)" else "$count preguntas falladas pendientes de repaso (a los 1, 3 y 7 días)"

    override fun levelOf(level: Int, max: Int) = "Nivel $level de $max"
    override val secondChanceBadge = "Segunda oportunidad"
    override fun levelUpFeedback(level: Int) = "¡Subes al nivel $level!"
    override val secondChanceWonFeedback = "¡Ahora sí! Lo has entendido."
    override val willRetryFeedback = "Al final te pondré otra parecida para que lo intentes otra vez."
    override val mascotCheers = listOf("¡Genial!", "¡Lo sabías!", "¡Qué crack!", "¡Sigue así!", "¡Bravo!")
    override val mascotEncourage = listOf("¡Casi! Fíjate bien.", "No pasa nada, así se aprende.", "¡La próxima la sacas!", "Equivocarse es parte de aprender.")
    override val mascotThinking = listOf("¡Tú puedes!", "Piénsalo con calma.", "Vamos a por ella.", "¡Concéntrate!")
    override fun homeBubble(locked: Boolean, streak: Int) = when {
        streak >= 2 -> "¡Llevas $streak días seguidos! ¿Seguimos?"
        locked -> "¿Hacemos un reto para desbloquear tus juegos?"
        else -> "¡A jugar! Y luego otro reto, ¿vale?"
    }

    override fun starsCount(stars: Int) = if (stars == 1) "1 estrella" else "$stars estrellas"
    override fun streakDays(days: Int) = if (days == 1) "1 día" else "$days días"
    override val mapTitle = "Tu camino"
    override val startHere = "¡Empieza aquí!"
    override val albumButton = "Pegatinas"
    override val avatarButton = "Mi amigo"
    override val switchChild = "Cambiar"
    override val levelUpsTitle = "¡Has subido de nivel!"
    override fun levelUpLine(skill: Skill, level: Int) = "${skillName(skill)}: nivel $level de 5"
    override fun secondChancesLine(count: Int) =
        if (count == 1) "Has acertado 1 segunda oportunidad: ¡ya lo entiendes!" else "Has acertado $count segundas oportunidades: ¡ya lo entiendes!"
    override val perfectSession = "¡Reto perfecto, sin ningún fallo!"
    override val newStickersTitle = "¡Pegatinas nuevas!"
    override val stickersTitle = "Mi álbum de pegatinas"
    override fun stickersCount(owned: Int, total: Int) = "Tienes $owned de $total"
    override fun stickerName(sticker: Sticker) = when (sticker) {
        Sticker.FIRST_STEP -> "Primer paso"
        Sticker.FIVE_CHALLENGES -> "5 retos"
        Sticker.TWENTY_CHALLENGES -> "20 retos"
        Sticker.PERFECT -> "Perfecto"
        Sticker.FIVE_PERFECT -> "Cinco perfectos"
        Sticker.STREAK_3 -> "Racha de 3"
        Sticker.STREAK_7 -> "Racha de 7"
        Sticker.STARS_25 -> "25 estrellas"
        Sticker.STARS_100 -> "100 estrellas"
        Sticker.STARS_250 -> "250 estrellas"
        Sticker.CLIMBER -> "Escalador"
        Sticker.SUMMIT -> "Cima"
        Sticker.SECOND_CHANCE -> "Segunda oportunidad"
        Sticker.COMEBACK -> "Remontada"
        Sticker.FIXER -> "Arreglafallos"
        Sticker.EXPLORER -> "Explorador"
        Sticker.DAILY_1 -> "Reto del día"
        Sticker.DAILY_3 -> "Tres soles"
        Sticker.DAILY_7 -> "Semana dorada"
        Sticker.DAILY_15 -> "Quince días"
        Sticker.DAILY_30 -> "Leyenda diaria"
    }
    override fun stickerHow(sticker: Sticker) = when (sticker) {
        Sticker.FIRST_STEP -> "Termina tu primer reto"
        Sticker.FIVE_CHALLENGES -> "Termina 5 retos"
        Sticker.TWENTY_CHALLENGES -> "Termina 20 retos"
        Sticker.PERFECT -> "Haz un reto sin fallos"
        Sticker.FIVE_PERFECT -> "Haz 5 retos sin fallos"
        Sticker.STREAK_3 -> "Practica 3 días seguidos"
        Sticker.STREAK_7 -> "Practica 7 días seguidos"
        Sticker.STARS_25 -> "Consigue 25 estrellas"
        Sticker.STARS_100 -> "Consigue 100 estrellas"
        Sticker.STARS_250 -> "Consigue 250 estrellas"
        Sticker.CLIMBER -> "Llega al nivel 3 en algo"
        Sticker.SUMMIT -> "Llega al nivel 5 en algo"
        Sticker.SECOND_CHANCE -> "Acierta una segunda oportunidad"
        Sticker.COMEBACK -> "Acierta un repaso de un fallo antiguo"
        Sticker.FIXER -> "Arregla un fallo repetido"
        Sticker.EXPLORER -> "Haz un reto de cada asignatura"
        Sticker.DAILY_1 -> "Exclusiva: haz tu primer reto del día"
        Sticker.DAILY_3 -> "Exclusiva: haz 3 retos del día"
        Sticker.DAILY_7 -> "Exclusiva: haz 7 retos del día"
        Sticker.DAILY_15 -> "Exclusiva: haz 15 retos del día"
        Sticker.DAILY_30 -> "Exclusiva: haz 30 retos del día"
    }
    override val avatarTitle = "Mi amigo Bip"
    override val avatarBody = "Cada respuesta correcta es una estrella. Con más estrellas desbloqueas colores y gorros."
    override val colorsTitle = "Colores"
    override val skinsTitle = "Disfraces"
    override fun skinName(skin: Skin) = when (skin) {
        Skin.CLASSIC -> "Clásico"
        Skin.CAT -> "Gatito"
        Skin.PANDA -> "Panda"
        Skin.TIGER -> "Tigre"
        Skin.DINO -> "Dinosaurio"
        Skin.UNICORN -> "Unicornio"
        Skin.ROBOT -> "Robot"
        Skin.SUPERHERO -> "Superhéroe"
        Skin.PIRATE -> "Pirata"
        Skin.NINJA -> "Ninja"
        Skin.ASTRONAUT -> "Astronauta"
    }
    override val hatsTitle = "Gorros"
    override fun hatName(hat: Hat) = when (hat) {
        Hat.NONE -> "Sin gorro"
        Hat.CAP -> "Gorra"
        Hat.BOW -> "Lazo"
        Hat.PARTY -> "De fiesta"
        Hat.CROWN -> "Corona"
        Hat.WIZARD -> "De mago"
    }
    override fun starsNeeded(stars: Int) = "Necesitas $stars"
    override val mascotName = "Bip, tu amigo"

    override val whoPlays = "¿Quién va a jugar?"
    override val addChild = "Añadir hijo o hija"
    override val childrenTitle = "Hijos"
    override val childrenBody = "Cada uno tiene su curso, sus niveles, sus pegatinas y su tiempo de juego."
    override val playingNow = "Jugando ahora"
    override val removeChild = "Quitar"
    override fun removeChildConfirm(name: String) = "¿Seguro? Se borrará todo el progreso de $name."
    override val cancel = "Cancelar"
    override val confirm = "Sí, quitar"

    override val pinEnterTitle = "Zona de padres"
    override val pinEnterBody = "Escribe tu PIN de 4 cifras"
    override val pinCreateTitle = "Crea un PIN de padres"
    override val pinCreateBody = "Así solo tú podrás cambiar los ajustes y dar tiempo de juego. Elige 4 cifras."
    override val pinRepeat = "Repite el PIN"
    override val pinMismatch = "Los dos PIN no coinciden. Vuelve a empezar."
    override fun pinWrong(triesLeft: Int) = if (triesLeft == 1) "PIN incorrecto. Te queda 1 intento." else "PIN incorrecto. Te quedan $triesLeft intentos."
    override fun pinBlocked(seconds: Int) = "Demasiados intentos. Espera $seconds s."
    override val pinSkip = "Ahora no"
    override val pinForgot = "¿Has olvidado el PIN?"
    override fun pinForgotQuestion(a: Int, b: Int) = "¿Cuánto es $a × $b?"
    override val pinForgotWrong = "No es correcto."
    override val pinSectionTitle = "PIN de padres"
    override val pinOn = "El PIN está activado: hace falta para entrar aquí."
    override val pinOff = "Sin PIN: cualquiera puede entrar en esta zona."
    override val pinCreate = "Crear PIN"
    override val pinChange = "Cambiar PIN"
    override val pinRemove = "Quitar PIN"

    override val weeklyTitle = "Resumen de la semana"
    override fun weeklyLines(summary: WeeklySummary): List<String> {
        if (summary.isEmpty) return listOf("Esta semana todavía no ha practicado. ¡Un reto corto al día es suficiente!")
        val lines = mutableListOf<String>()
        val accuracy = summary.accuracy?.let { " con un ${percent(it)}% de aciertos" }.orEmpty()
        lines += "Ha hecho ${summary.sessions} ${if (summary.sessions == 1) "reto" else "retos"} y ha respondido ${summary.answered} preguntas$accuracy."
        summary.accuracyChange?.let { change ->
            val points = percent(kotlin.math.abs(change))
            if (points >= 3) lines += if (change > 0) "Acierta $points puntos más que la semana anterior." else "Acierta $points puntos menos que la semana anterior."
        }
        if (summary.climbed.isNotEmpty()) {
            lines += "Ha subido de nivel en " + summary.climbed.entries.joinToString(", ") { "${skillName(it.key)} (nivel ${it.value})" } + "."
        }
        summary.mostImproved?.let { lines += "Donde más ha mejorado: ${skillName(it)}." }
        summary.needsHelp?.let { lines += "Le cuesta ${skillName(it).lowercase()}: os vendría bien practicarlo juntos un rato." }
        if (summary.fixedThisWeek.isNotEmpty()) {
            lines += "Fallos arreglados: " + summary.fixedThisWeek.joinToString(", ") { mistakeName(it) } + "."
        }
        if (summary.stickersThisWeek > 0) lines += "Ha ganado ${summary.stickersThisWeek} ${if (summary.stickersThisWeek == 1) "pegatina" else "pegatinas"}."
        if (summary.streakDays >= 2) lines += "Lleva ${summary.streakDays} días seguidos practicando."
        return lines
    }
    override fun trendWord(trend: Double?) = when {
        trend == null -> ""
        trend > 0.05 -> "subiendo"
        trend < -0.05 -> "bajando"
        else -> "estable"
    }
    override val familyTab = "Familia"

    override val appearanceTitle = "Aspecto y accesibilidad"
    override val themeLabel = "Tema"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "Automático"
        ThemeMode.LIGHT -> "Claro"
        ThemeMode.DARK -> "Oscuro"
    }
    override val textSizeLabel = "Tamaño de letra"
    override fun textSizeName(size: TextSize) = when (size) {
        TextSize.NORMAL -> "Normal"
        TextSize.LARGE -> "Grande"
        TextSize.EXTRA_LARGE -> "Muy grande"
    }
    override val colorBlindSwitch = "Colores para daltonismo"
    override val colorBlindBody = "Azul para acierto y naranja para fallo, siempre con un icono, en lugar de verde y rojo."
    override val soundsSwitch = "Sonidos"
    override val vibrationSwitch = "Vibración al pulsar"
    override val correctLabel = "Correcto"
    override val wrongLabel = "Incorrecto"
    override fun subjectNodeDescription(subject: String, level: Int) = "$subject, nivel $level de 5. Toca para empezar el reto."

    override val missionsTitle = "Misiones de hoy"
    override fun missionText(mission: Mission) = when (mission.kind) {
        MissionKind.CHALLENGES -> if (mission.target == 1) "Termina 1 reto" else "Termina ${mission.target} retos"
        MissionKind.CORRECT -> "Acierta ${mission.target} preguntas"
        MissionKind.RUN -> "Acierta ${mission.target} seguidas"
        MissionKind.SUBJECT -> "Haz un reto de ${subjectName(mission.subject ?: Subject.MATH)}"
        MissionKind.PERFECT -> "Haz un reto sin ningún fallo"
    }
    override fun missionsHint(starsEach: Int, allDoneStars: Int) = "+$starsEach estrellas cada una. Si haces las tres: +$allDoneStars y una entrada para Parejas."
    override val missionsAllDone = "¡Misiones de hoy completadas! Mañana habrá nuevas."
    override val missionsDoneTitle = "¡Misiones cumplidas!"
    override fun missionsStarsLine(stars: Int) = "+$stars estrellas extra"

    override val helpButton = "Ayuda: quitar dos"
    override val helpedFeedback = "Lo has conseguido con ayuda. La próxima vez prueba sin ella para subir de nivel."

    override val islandButton = "Mi isla"
    override val islandTitle = "La isla de Bip"
    override val islandBody = "Cada reto que terminas hace crecer la isla. ¡Lo importante es intentarlo!"
    override fun islandNext(item: IslandItem, challengesLeft: Int) =
        "Próximo: ${islandItemName(item).lowercase()}. " + if (challengesLeft == 1) "Te falta 1 reto." else "Te faltan $challengesLeft retos."
    override val islandComplete = "¡Has construido toda la isla!"
    override fun islandItemName(item: IslandItem) = when (item) {
        IslandItem.FLOWERS -> "Flores"
        IslandItem.BUSH -> "Arbusto"
        IslandItem.PALM -> "Palmera"
        IslandItem.TENT -> "Tienda de campaña"
        IslandItem.FLAG -> "Bandera"
        IslandItem.HOUSE -> "Casita"
        IslandItem.WINDMILL -> "Molino"
        IslandItem.BOAT -> "Barco"
        IslandItem.LIGHTHOUSE -> "Faro"
        IslandItem.RAINBOW -> "Arcoíris"
        IslandItem.CASTLE -> "Castillo"
        IslandItem.BALLOON -> "Globo"
    }
    override val islandNewTitle = "¡Algo nuevo en tu isla!"
    override val memoryTitle = "Parejas"
    override val memoryBody = "Encuentra las parejas con los menos movimientos posibles. Entrena la memoria."
    override fun memoryTickets(tickets: Int) = if (tickets == 1) "Tienes 1 entrada" else "Tienes $tickets entradas"
    override val memoryPlay = "Jugar a Parejas"
    override val memoryNoTickets = "Supera un reto o haz las 3 misiones para ganar una entrada."
    override fun memoryMoves(moves: Int) = "Movimientos: $moves"
    override fun memoryBest(moves: Int) = "Tu mejor marca: $moves movimientos"
    override fun memoryDone(moves: Int, best: Int) =
        if (moves <= best) "¡Lo has hecho en $moves movimientos! Es tu mejor marca." else "¡Lo has hecho en $moves movimientos! Tu mejor marca: $best."
    override val memoryCardDescription = "Carta boca abajo"
    override fun ticketLine(tickets: Int) = if (tickets == 1) "+1 entrada para Parejas" else "+$tickets entradas para Parejas"

    override fun shieldCount(count: Int) = if (count == 1) "1 escudo" else "$count escudos"
    override val shieldExplained = "Cada 5 días seguidos ganas un escudo. Si un día no puedes jugar, el escudo protege tu racha."
    override fun shieldsUsedLine(count: Int) = if (count == 1) "Un escudo ha protegido tu racha." else "$count escudos han protegido tu racha."
    override val shieldEarnedLine = "¡Has ganado un escudo para tu racha!"

    override val goalsTitle = "Mis premios"
    override fun goalProgress(progress: Int, total: Int) = "$progress de $total estrellas"
    override val goalReached = "¡Conseguido! Pídeselo a tu familia."
    override fun goalReachedLine(title: String) = "¡Has conseguido tu premio: $title!"
    override val goalsParentTitle = "Premios de la familia"
    override val goalsParentBody = "Poned juntos un premio de verdad y cuántas estrellas cuesta. Cuenta las estrellas que gane desde hoy."
    override val goalNameLabel = "Premio (por ejemplo: ir al parque)"
    override val goalStarsLabel = "Estrellas"
    override val goalAdd = "Añadir premio"
    override val goalGiven = "Ya se lo hemos dado"
    override val goalDelete = "Quitar"
    override fun goalsMax(max: Int) = "Como mucho $max premios a la vez."

    override val bedtimeTitle = "Hora de dormir"
    override val bedtimeBody = "A esa hora se acaba el tiempo de juego, el dispositivo se bloquea y Bip se va a dormir hasta la mañana."
    override val bedtimeSwitch = "Activar hora de dormir"
    override val bedtimeFrom = "Desde las"
    override val bedtimeTo = "Hasta las"
    override val sleepingTitle = "Bip está durmiendo"
    override val goodNight = "¡Buenas noches! Mañana seguimos."
    override fun sleepingBody(endHour: Int) = "Es hora de descansar. Seguimos jugando mañana a las ${hourLabel(endHour)}."
    override fun hourLabel(hour: Int) = "${hour.toString().padStart(2, '0')}:00"

    override val lightningTitle = "Ronda relámpago"
    override val lightningBody = "¿Cuántas cuentas aciertas en 60 segundos? No cambia tu nivel: es para entrenar la agilidad."
    override val lightningStart = "¡Empezar!"
    override fun lightningBest(best: Int) = "Tu récord: $best"
    override fun lightningScore(score: Int) = "Aciertos: $score"
    override val lightningTimeUp = "¡Tiempo!"
    override fun lightningResult(score: Int, record: Boolean) =
        if (record) "¡Nuevo récord! Has acertado $score." else "Has acertado $score. ¡Sigue entrenando!"
    override fun lightningStars(stars: Int) = if (stars == 1) "+1 estrella" else "+$stars estrellas"
    override val lightningAgain = "Otra vez"

    override val breatheTitle = "Respira con Bip"
    override val breatheIn = "Coge aire despacio…"
    override val breatheOut = "Y suéltalo poco a poco…"
    override val breatheOffer = "¿Respiramos juntos un momento? Con calma todo sale mejor."
    override val breatheDone = "Ya estoy listo"
    override fun breatheCount(index: Int, total: Int) = "Respiración $index de $total"
    override val breatheButton = "Calma"
    override val breatheEnd = "¡Muy bien! Ahora tu cabeza está lista para pensar."

    override val diplomasTitle = "Mis diplomas"
    override val diplomasEmpty = "Llega al nivel 5 en una habilidad para ganar tu primer diploma."
    override val diplomaNew = "¡Diploma nuevo!"
    override val diplomaHeading = "DIPLOMA"
    override val diplomaAwardedTo = "Se concede a"
    override fun diplomaFor(skill: String, grade: String) = "por dominar ${skill.lowercase()} en el nivel más alto de $grade"
    override fun dateLong(date: LocalDate) = "${date.day} de " + listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
    )[date.month.ordinal] + " de ${date.year}"
    override val diplomaSigned = "Firmado: Bip"
    override val diplomaOpen = "Ver diploma"

    override fun seasonLine(season: Season) = when (season) {
        Season.WINTER_HOLIDAYS -> "¡La isla se ha vestido de Navidad!"
        Season.AUTUMN -> "¡Ha llegado el otoño a la isla!"
        Season.SPRING -> "¡Primavera en la isla: han venido las mariposas!"
        Season.SUMMER -> "¡Verano en la isla! Bip ha sacado la sombrilla."
        Season.NONE -> null
    }

    override val timeOnlyWhilePlaying = "El tiempo solo baja mientras juegas"
    override val timeAlmostOver = "¡Te queda poco tiempo de juego!"
    override val lockedNowTitle = "¡Bloqueado!"
    override fun lockedNowBody(name: String) = "Listo: el tiempo de juego está bloqueado. $name tendrá que hacer un reto para volver a jugar."
    override val grantedTitle = "¡Hecho!"
    override fun grantedBody(name: String, minutes: Int) = "$name tiene $minutes minutos más de juego. Solo se gastan mientras juega."
    override val gotIt = "¡Entendido!"
    override val comingSoonTitle = "Próximamente, más asignaturas"
    override val comingSoonBody = "Estamos preparando nuevas asignaturas para aprender todavía más."
    override val comingSoonSubjects = listOf("Inglés", "Historia", "Música", "Arte", "Programación")
    override val comingSoonLanguagesTitle = "Próximamente, más idiomas"
    override val comingSoonLanguages = listOf("Francés", "Alemán", "Italiano", "Portugués", "Catalán")
    override val tourTitles = listOf(
        "Aprende y gana tiempo de juego",
        "Bip te acompaña",
        "Los padres deciden",
        "El tiempo se cuida solo",
        "¡Todo listo!",
    )
    override val tourBodies = listOf(
        "Cada reto de Matemáticas, Lengua o Ciencias que completas te da minutos para jugar a tus juegos favoritos.",
        "Gana estrellas para conseguir pegatinas, disfraces para Bip y cosas nuevas para tu isla.",
        "En la zona de padres, protegida con un PIN, se eligen los minutos por reto, las asignaturas y la hora de dormir.",
        "Cuando se acaba el tiempo, los juegos que eligen los padres se bloquean. El tiempo solo baja mientras juegas y te avisamos cuando queda poco.",
        "Ahora creamos el perfil del niño o la niña y empieza la aventura.",
    )
    override val tourSkip = "Saltar"
    override val tourDone = "¡Vamos!"
    override val otherPhoneCopy = "Copiar progreso"
    override val demoButton = "Ver una demo de 1 minuto"
    override val demoLabel = "DEMO · PlayKey funciona solo"
    override val demoExit = "Salir"
    override val demoCaptions = listOf(
        "Bip saluda. El niño ve su tiempo de juego, el reto del día, sus misiones y el jefe de la semana.",
        "Retos adaptados a su curso: tres aciertos seguidos suben de nivel. ¡Confeti!",
        "Si falla, el detective de errores ve por qué, le da una pista y le dará otra oportunidad.",
        "Cada reto superado es un paso en la aventura de Bip: bosque, playa, montañas… hasta el espacio.",
        "Las estrellas desbloquean colores, gorros, disfraces y complementos para Bip.",
        "Medallas de bronce a diamante, pegatinas y diplomas al dominar un tema.",
        "La isla de Bip crece con cada reto y cambia con las estaciones.",
        "Los padres ven el informe semanal, la actividad y qué le cuesta, protegido con PIN.",
        "Y todo funciona sin internet en Android, iPhone, ordenador y web. ¡Eso es PlayKey!",
    )
    override val otherPhoneTitle = "Ver el progreso en otro móvil"
    override fun otherPhoneBody(name: String) = "Envía el progreso de $name al móvil de otro adulto (por WhatsApp o email). Allí, en esta misma tarjeta, se pega y se ve su informe semanal. Sin cuentas ni internet: para ponerlo al día, se vuelve a enviar."
    override val otherPhoneShare = "Enviar progreso"
    override val followTitle = "Pegar el progreso que te han enviado"
    override val followHint = "Pega aquí la línea que empieza por PLAYKEY-PROGRESS"
    override val followButton = "Ver su progreso"
    override fun followDone(name: String) = "Listo: el progreso de $name está en la pestaña Progreso."
    override fun followedFrom(name: String, days: Int) = "$name, desde otro móvil · " + when (days) {
        0 -> "enviado hoy"
        1 -> "enviado ayer"
        else -> "enviado hace $days días"
    }
    override val unfollow = "Quitar"
    override val widgetMinutes = "min de juego"
    override val widgetLocked = "Bloqueado: haz un reto"
    override val widgetDailyDone = "Reto del día: ¡hecho!"
    override fun widgetDaily(subject: String) = "Reto del día: $subject"
    override val highContrastSwitch = "Alto contraste"
    override val reduceMotionSwitch = "Menos animaciones"
    override val reduceMotionBody = "Sin confeti, saltos ni deslizamientos, para niños a los que el movimiento les distrae o marea."
    override val schoolBubble = "¡Ahora toca aprender en el cole!"
    override val schoolTitle = "Hora del cole"
    override fun schoolBody(endHour: Int) = "Ahora no se puede jugar ni ganar tiempo. Volvemos a las $endHour:00."
    override val schoolTimeTitle = "Horario del colegio"
    override val schoolTimeBody = "En estas horas no se puede usar ni ganar tiempo de juego, y los retos esperan."
    override val schoolTimeSwitch = "Activar el horario del colegio"
    override fun weekdayShort(isoDay: Int) = listOf("L", "M", "X", "J", "V", "S", "D")[(isoDay - 1).coerceIn(0, 6)]
    override val guardiansTitle = "Otros adultos"
    override val guardiansBody = "Abuelos, cuidadores o el otro padre o madre pueden tener su propio PIN. En la actividad se verá quién dio tiempo o bloqueó."
    override val guardianNameLabel = "Nombre (por ejemplo, Abuela)"
    override val guardianPinLabel = "Su PIN de 4 cifras"
    override val guardianAdd = "Añadir adulto"
    override val guardianError = "Ese PIN ya lo usa otro adulto, o falta algún dato."
    override fun guardianSignedIn(name: String) = "Has entrado como $name"
    override val mainAdult = "Adulto principal"
    override val typeAnswersSwitch = "Responder escribiendo"
    override fun typeAnswersBody(dictation: Boolean) = "Las cuentas se escriben con el teclado en vez de elegir entre opciones, así no se acierta por descarte" +
        if (dictation) ". En ortografía, la voz dicta la palabra y hay que escribirla." else "."
    override val listenAgain = "Escuchar otra vez"
    override val typeWord = "Escribe aquí"
    override val adventureButton = "Aventura"
    override val adventureTitle = "La aventura de Bip"
    override fun adventureBody(zone: String) = "Cada reto superado es un paso más. Ahora estás en: $zone."
    override fun adventureProgress(steps: Int, total: Int) = "$steps de $total casillas"
    override val adventureFinished = "¡Has recorrido todo el mapa! Eres un gran aventurero."
    override fun adventureLocked(missing: Int) = if (missing == 1) "Falta 1 reto" else "Faltan $missing retos"
    override fun adventureNewZone(zone: String) = "¡Nueva zona en la aventura: $zone!"
    override fun zoneName(zone: dev.playkey.engine.Zone) = when (zone) {
        dev.playkey.engine.Zone.FOREST -> "El bosque"
        dev.playkey.engine.Zone.BEACH -> "La playa"
        dev.playkey.engine.Zone.MOUNTAIN -> "Las montañas"
        dev.playkey.engine.Zone.DESERT -> "El desierto"
        dev.playkey.engine.Zone.VOLCANO -> "El volcán"
        dev.playkey.engine.Zone.SPACE -> "El espacio"
    }
    override val bossTitle = "¡El jefe de la semana!"
    override fun bossBody(questions: Int) = "Vuelve con las $questions preguntas que fallaste esta semana. ¿Puedes con él?"
    override fun bossReward(stars: Int) = "Si le ganas: $stars estrellas extra"
    override val bossGo = "¡A por el jefe!"
    override val bossBeatenTitle = "¡Has vencido al jefe!"
    override fun bossBeatenLine(stars: Int) = "Ya dominas tus fallos de la semana. +$stars estrellas"
    override val accessoriesTitle = "Complementos"
    override fun accessoryName(accessory: dev.playkey.model.Accessory) = when (accessory) {
        dev.playkey.model.Accessory.NONE -> "Nada"
        dev.playkey.model.Accessory.GLASSES -> "Gafas"
        dev.playkey.model.Accessory.BOWTIE -> "Pajarita"
        dev.playkey.model.Accessory.SCARF -> "Bufanda"
        dev.playkey.model.Accessory.SUNGLASSES -> "Gafas de sol"
        dev.playkey.model.Accessory.HEADPHONES -> "Cascos"
    }
    override val goalWantIt = "¡Lo quiero!"
    override val goalRequested = "¡Pedido! Tu familia ya lo sabe."
    override fun goalRequestedParent(name: String) = "$name lo ha pedido"
    override fun notifyRewardTitle(name: String, title: String) = "$name ha pedido su premio: $title"
    override val notifyRewardBody = "Lo ha conseguido con sus estrellas. Márcalo como dado en la zona de padres."
    override val goalIdeasTitle = "Ideas"
    override val goalIdeas = listOf("Ir al parque" to 20, "Elegir la cena" to 40, "Peli en familia" to 60, "Noche de juegos de mesa" to 60, "Excursión especial" to 150)
    override val rewardsHistoryTitle = "Premios ya dados"
    override fun rewardGivenLine(title: String, stars: Int) = "$title ($stars estrellas)"
    override val groupLimitsTitle = "Límite diario por tipo de app"
    override val groupLimitsBody = "Aunque tenga tiempo ganado, cada tipo de app tiene un máximo al día. 0 = sin límite."
    override fun groupName(group: dev.playkey.model.AppGroup) = when (group) {
        dev.playkey.model.AppGroup.GAMES -> "Juegos"
        dev.playkey.model.AppGroup.VIDEO -> "Vídeos"
        dev.playkey.model.AppGroup.SOCIAL -> "Redes sociales"
    }
    override fun groupLimitLabel(group: dev.playkey.model.AppGroup, minutes: Int, usedToday: Int) =
        "${groupName(group)} (hoy: $usedToday min)"
    override fun limitReachedTitle(group: dev.playkey.model.AppGroup) = when (group) {
        dev.playkey.model.AppGroup.GAMES -> "Se acabaron los juegos por hoy"
        dev.playkey.model.AppGroup.VIDEO -> "Se acabaron los vídeos por hoy"
        dev.playkey.model.AppGroup.SOCIAL -> "Se acabaron las redes por hoy"
    }
    override fun limitReachedBody(group: dev.playkey.model.AppGroup, minutes: Int) =
        "Ya has usado tus $minutes min de ${groupName(group).lowercase()} de hoy. Puedes usar tu tiempo en otra cosa o volver mañana."
    override val notifyTitle = "Avisos para padres"
    override fun notifyBody(name: String) = "Recibe una notificación en este dispositivo cuando ${name.ifBlank { "el niño" }} gana tiempo de juego o se le acaba."
    override val notifySwitch = "Avisarme"
    override val notifyPermission = "Permitir notificaciones"
    override val notifyPermissionMissing = "Falta el permiso de notificaciones"
    override fun notifyEarnedTitle(name: String, minutes: Int) = "$name ha ganado $minutes min de juego"
    override fun notifyEarnedBody(subject: String, correct: Int, answered: Int) = "Ha terminado un reto de $subject con $correct de $answered aciertos."
    override fun notifyTimeUpTitle(name: String) = "Se acabó el tiempo de juego de $name"
    override val notifyTimeUpBody = "Los juegos se han bloqueado hasta el próximo reto."
    override val activityTitle = "Actividad reciente"
    override val activityEmpty = "Todavía no hay actividad."
    override fun activityLine(kind: dev.playkey.model.ActivityKind, minutes: Int) = when (kind) {
        dev.playkey.model.ActivityKind.EARNED -> "Ganó $minutes min con un reto"
        dev.playkey.model.ActivityKind.GIVEN -> "Le diste $minutes min"
        dev.playkey.model.ActivityKind.LOCKED -> "Bloqueaste el tiempo de juego"
        dev.playkey.model.ActivityKind.TIME_UP -> "Se le acabó el tiempo de juego"
    }
    override val today = "Hoy"
    override val backupTitle = "Sin internet y copia de seguridad"
    override val offlineNote = "PlayKey funciona sin internet: todo se guarda solo en este dispositivo y no se envía a ningún servidor."
    override val backupBody = "Para cambiar de móvil o reinstalar sin perder estrellas, disfraces ni progreso, haz una copia y guárdala, por ejemplo en una nota o en un correo para ti."
    override val backupCopy = "Copiar la copia de seguridad"
    override val backupShare = "Compartir la copia"
    override val backupCopied = "Copiada. Pégala en una nota o en un correo para guardarla."
    override val restoreTitle = "Restaurar una copia"
    override val restoreHint = "Pega aquí la copia (empieza por PLAYKEY-BACKUP)"
    override val restoreButton = "Restaurar"
    override val restoreConfirm = "Se sustituirá todo lo de este dispositivo (niños, progreso y ajustes) por la copia. ¿Continuar?"
    override val restoreDone = "¡Copia restaurada!"
    override val restoreInvalid = "Esa copia no es válida. Comprueba que la has pegado entera."
    override val parentTourTitles = listOf(
        "Progreso",
        "Cuánto tiempo se gana",
        "Bloquear juegos y apps",
        "Hora de dormir",
        "Familia",
        "Ideas",
    )
    override val parentTourBodies = listOf(
        "Aquí está el informe semanal: retos, aciertos, en qué mejora y qué le cuesta. Puedes enviarlo por correo.",
        "En Ajustes eliges los minutos por cada acierto, el máximo de minutos al día y las asignaturas que practica.",
        "En «Bloquear este dispositivo» activa el bloqueo, da el permiso y pulsa «Elegir qué se bloquea» para marcar los juegos y apps.",
        "Más abajo puedes poner un horario de noche: mientras dura, PlayKey no deja jugar.",
        "Añade más niños, cambia el PIN y activa que Bip lea las preguntas en voz alta.",
        "Cuéntanos qué mejorarías. Leemos todas las sugerencias.",
    )
    override fun parentTourLabel(step: Int, total: Int) = "GUÍA · $step DE $total"
    override val parentTourAgain = "Ver otra vez la guía de la zona de padres"
    override fun pinForgotBody(questions: Int) = "Para comprobar que eres una persona adulta, resuelve $questions multiplicaciones seguidas. Si fallas, empiezan otras nuevas."
    override fun pinForgotStep(step: Int, total: Int) = "Multiplicación $step de $total"
    override val pinResetTitle = "PIN borrado: crea uno nuevo"
    override val pinResetBody = "El progreso de los niños sigue intacto. Elige 4 cifras nuevas que recuerdes."
    override val medalsTitle = "Medallas"
    override val medalsBody = "Bronce, plata, oro y diamante: cuanto más practicas, mejor medalla."
    override fun medalName(kind: dev.playkey.engine.MedalKind) = when (kind) {
        dev.playkey.engine.MedalKind.STREAK -> "Constancia"
        dev.playkey.engine.MedalKind.CHALLENGES -> "Retos"
        dev.playkey.engine.MedalKind.STARS -> "Estrellas"
        dev.playkey.engine.MedalKind.MASTERY -> "Maestría"
        dev.playkey.engine.MedalKind.PERFECT -> "Perfectos"
        dev.playkey.engine.MedalKind.DAILY -> "Reto del día"
    }
    override fun tierName(tier: Int) = when (tier) {
        0 -> "Sin medalla"
        1 -> "Bronce"
        2 -> "Plata"
        3 -> "Oro"
        else -> "Diamante"
    }
    override fun medalGoal(kind: dev.playkey.engine.MedalKind, value: Int, goal: Int) = when (kind) {
        dev.playkey.engine.MedalKind.STREAK -> "$value de $goal días seguidos"
        dev.playkey.engine.MedalKind.CHALLENGES -> "$value de $goal retos"
        dev.playkey.engine.MedalKind.STARS -> "$value de $goal estrellas"
        dev.playkey.engine.MedalKind.MASTERY -> "$value de $goal temas dominados"
        dev.playkey.engine.MedalKind.PERFECT -> "$value de $goal retos sin fallos"
        dev.playkey.engine.MedalKind.DAILY -> "$value de $goal retos del día"
    }
    override fun newMedalLine(kind: dev.playkey.engine.MedalKind, tier: Int) = "¡Nueva medalla de ${tierName(tier).lowercase()}: ${medalName(kind)}!"
    override val dailyTitle = "Reto del día"
    override fun dailyBody(subject: String) = "Hoy toca $subject. Es el mismo reto para toda la familia."
    override fun dailyReward(stars: Int) = "Premio: +$stars estrellas y pegatinas exclusivas"
    override val dailyGo = "¡A por él!"
    override val dailyDone = "¡Hecho! Mañana habrá un reto nuevo."
    override val dailyDoneTitle = "¡Reto del día superado!"
    override fun dailyDoneLine(stars: Int) = "+$stars estrellas extra"
    override val readAloudButton = "Escuchar la pregunta"
    override val readAloudSwitch = "Leer las preguntas en voz alta"
    override val readAloudBody = "Bip lee cada pregunta nada más aparecer. El botón del altavoz siempre la vuelve a leer."
    override val weeklyReportTitle = "Informe semanal"
    override fun weeklyHeadline(name: String, sessions: Int) = when (sessions) {
        0 -> "Esta semana $name todavía no ha practicado"
        1 -> "Esta semana $name hizo 1 reto"
        else -> "Esta semana $name hizo $sessions retos"
    }
    override val weeklyPeriod = "Últimos 7 días"
    override val statChallenges = "retos"
    override val statQuestions = "preguntas"
    override val statAccuracy = "aciertos"
    override val statStreak = "días seguidos"
    override fun weeklyVsLast(points: Int): String {
        val n = kotlin.math.abs(points)
        val unit = if (n == 1) "punto" else "puntos"
        return if (points >= 0) "$n $unit más de aciertos que la semana pasada" else "$n $unit menos de aciertos que la semana pasada"
    }
    override val weeklyImproved = "Ha mejorado en"
    override val weeklyStruggles = "Le cuesta"
    override val weeklyStrugglesTip = "Practicadlo juntos un rato: con 5 minutos al día se nota."
    override val weeklyFixed = "Fallos que ya no comete"
    override fun weeklyStickers(count: Int) = if (count == 1) "Ha ganado 1 pegatina" else "Ha ganado $count pegatinas"
    override val weeklyEmptyTip = "Un reto corto al día es suficiente para avanzar."
    override val weeklyShare = "Enviar el informe por correo"
    override val blockedTitle = "¡Alto ahí! ⏰"
    override fun blockedBody(app: String) = "Se acabó el tiempo para $app. ¡Manos a la obra! Haz un reto con Bip y gana minutos de juego 💪"
    override val blockedGo = "¡A por el reto!"
    override val blockedLater = "Luego"
    override fun lowTimeTitle(left: String) = "⏰ ¡Solo te quedan $left de juego!"
    override val lowTimeBody = "Ve terminando: dentro de poco vuelve PlayKey."
    override val twoMinutesLeft = "2 minutos"
    override val thirtySecondsLeft = "30 segundos"

    override val suggestionsTab = "Ideas"
    override val suggestionsTitle = "¿Qué podemos mejorar?"
    override val suggestionsBody = "Cuéntanos qué te gustaría que tuviera PlayKey, qué no funciona bien o qué asignatura echas de menos. Leemos todas las sugerencias."
    override fun suggestionKind(kind: SuggestionKind) = when (kind) {
        SuggestionKind.IDEA -> "Idea nueva"
        SuggestionKind.PROBLEM -> "Algo no funciona"
        SuggestionKind.QUESTIONS -> "Preguntas y temas"
        SuggestionKind.OTHER -> "Otra cosa"
    }
    override val suggestionHint = "Escribe aquí tu sugerencia"
    override val suggestionSend = "Enviar sugerencia"
    override val suggestionThanks = "¡Gracias! Hemos guardado tu sugerencia y se ha abierto tu correo para enviárnosla."
    override val suggestionsSent = "Tus sugerencias"
    override fun suggestionSubject(kind: SuggestionKind) = "Sugerencia para PlayKey: ${suggestionKind(kind)}"
}
