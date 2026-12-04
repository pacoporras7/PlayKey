package dev.playkey.content

import dev.playkey.model.Skill.GRAMMAR
import dev.playkey.model.Skill.LETTERS_AND_SOUNDS
import dev.playkey.model.Skill.SPELLING
import dev.playkey.model.Skill.VOCABULARY

/** Lengua castellana, from Infantil (0) to 6º de Primaria (6). */
internal object SpanishQuestions {
    val all = questionList {
        // ---------- Letras y sonidos (Infantil y 1º) ----------
        q(LETTERS_AND_SOUNDS, 0, 1, "¿Con qué letra empieza «sol»?", "S", "M", "P", "L", hint = "Di la palabra despacio: sssol.")
        q(LETTERS_AND_SOUNDS, 0, 2, "¿Con qué letra empieza «mamá»?", "M", "P", "S", "T")
        q(LETTERS_AND_SOUNDS, 0, 3, "¿Qué vocal falta? C _ S A", "A", "E", "O", "U")
        q(LETTERS_AND_SOUNDS, 0, 4, "¿Qué palabra rima con «gato»?", "pato", "perro", "mesa", "luna", hint = "Las palabras que riman terminan igual.")
        q(LETTERS_AND_SOUNDS, 1, 1, "¿Cuántas sílabas tiene «pelota»?", "3", "2", "4", "1", hint = "Da una palmada por cada trozo: pe-lo-ta.")
        q(LETTERS_AND_SOUNDS, 1, 2, "¿Qué palabra empieza por «pa»?", "pato", "mapa", "sopa", "lupa")
        q(LETTERS_AND_SOUNDS, 1, 3, "¿Qué palabra tiene cuatro sílabas?", "mariposa", "casa", "sol", "zapato")
        q(LETTERS_AND_SOUNDS, 1, 4, "¿Con qué letra empieza «queso»?", "Q", "K", "C", "G", hint = "«que» y «qui» se escriben con qu.")

        // ---------- Ortografía ----------
        q(SPELLING, 1, 1, "¿Qué palabra está bien escrita?", "casa", "kasa", "cassa", "casá")
        q(SPELLING, 1, 2, "El ___ ladra.", "perro", "pero", "perrro", "pperro", hint = "Entre vocales, la r fuerte se escribe rr.")
        q(SPELLING, 1, 3, "¿Qué palabra está bien escrita?", "campo", "canpo", "kampo", "campho", hint = "Antes de p y b siempre se escribe m.")
        q(SPELLING, 2, 1, "¿Qué palabra está bien escrita?", "guitarra", "gitarra", "guitara", "gitara", hint = "Para que suene «gi» suave delante de i, escribimos gui.")
        q(SPELLING, 2, 2, "¿Qué palabra está bien escrita?", "gigante", "jigante", "guigante", "gijante")
        q(SPELLING, 2, 3, "¿Qué pregunta está bien escrita?", "¿Cómo estás?", "Cómo estás?", "¿Cómo estás¿", "¿cómo estás", hint = "Las preguntas llevan ¿ al principio y ? al final.")
        q(SPELLING, 3, 1, "¿Qué palabra está bien escrita?", "cantaba", "cantava", "kantaba", "cantabá", hint = "Las terminaciones -aba se escriben con b.")
        q(SPELLING, 3, 2, "¿Qué palabra está bien escrita?", "hormiga", "ormiga", "hormija", "hormigha")
        q(SPELLING, 3, 3, "¿Qué palabra está bien escrita?", "canción", "cancion", "cansión", "canzión", hint = "Aguda terminada en n: lleva tilde.")
        q(SPELLING, 4, 1, "¿Qué palabra está bien escrita?", "árbol", "arbol", "árbool", "harbol", hint = "Es llana y no acaba en n, s o vocal: lleva tilde.")
        q(SPELLING, 4, 2, "¿Cuál es el plural de «lápiz»?", "lápices", "lápizes", "lapices", "lápises", hint = "La z cambia a c delante de e.")
        q(SPELLING, 4, 3, "¿Qué palabra está bien escrita?", "pingüino", "pinguino", "pingüíno", "pingino", hint = "Para que suene la u entre g e i hace falta diéresis.")
        q(SPELLING, 5, 2, "Este regalo es para ___.", "mí", "mi", "mío", "me", hint = "«mí» con tilde es pronombre; «mi» sin tilde va delante de un nombre.")
        q(SPELLING, 5, 3, "¿Qué palabra está bien escrita?", "televisión", "televición", "telebisión", "televisíon")
        q(SPELLING, 5, 4, "¿Qué palabra está bien escrita?", "recoger", "recojer", "recogér", "rrecoger", hint = "Los verbos acabados en -ger y -gir se escriben con g.")
        q(SPELLING, 6, 2, "No vino ___ estaba enfermo.", "porque", "por qué", "porqué", "por que", hint = "«porque» junto y sin tilde explica la causa.")
        q(SPELLING, 6, 3, "Vamos ___ la película.", "a ver", "haber", "aver", "a haber", hint = "«a ver» viene del verbo ver.")
        q(SPELLING, 6, 4, "He ___ los deberes.", "hecho", "echo", "exo", "hechado", hint = "«hecho» viene del verbo hacer.")

        // ---------- Vocabulario ----------
        q(VOCABULARY, 0, 1, "¿Cuál es una fruta?", "manzana", "silla", "zapato", "coche")
        q(VOCABULARY, 0, 2, "¿Qué animal vuela?", "pájaro", "perro", "pez", "caballo")
        q(VOCABULARY, 0, 3, "¿Qué es lo contrario de «grande»?", "pequeño", "alto", "rojo", "feliz")
        q(VOCABULARY, 1, 1, "¿Qué es lo contrario de «caliente»?", "frío", "templado", "grande", "rápido")
        q(VOCABULARY, 1, 2, "¿Qué es lo contrario de «arriba»?", "abajo", "dentro", "encima", "alto")
        q(VOCABULARY, 1, 3, "¿Qué palabra significa lo mismo que «contento»?", "alegre", "triste", "enfadado", "cansado")
        q(VOCABULARY, 2, 1, "¿Qué palabra significa lo mismo que «grande»?", "enorme", "diminuto", "delgado", "bajo")
        q(VOCABULARY, 2, 2, "¿Cuál es el diminutivo de «casa»?", "casita", "casota", "caserío", "casas")
        q(VOCABULARY, 2, 3, "¿Qué palabra es compuesta?", "sacapuntas", "lápiz", "goma", "mesa", hint = "Está formada por dos palabras: saca + puntas.")
        q(VOCABULARY, 3, 1, "¿Qué significa «gigantesco»?", "muy grande", "muy pequeño", "muy viejo", "muy ruidoso")
        q(VOCABULARY, 3, 2, "¿Qué es lo contrario de «antiguo»?", "moderno", "viejo", "enorme", "roto")
        q(VOCABULARY, 3, 3, "¿Qué palabra tiene un prefijo que significa «lo contrario»?", "deshacer", "hacer", "hacía", "hecho")
        q(VOCABULARY, 4, 2, "¿Qué significa «frágil»?", "que se rompe fácilmente", "muy pesado", "muy brillante", "difícil de encontrar")
        q(VOCABULARY, 4, 3, "¿Cómo se llama a quien es de Madrid?", "madrileño", "madrideño", "madrilense", "madrino")
        q(VOCABULARY, 4, 4, "El surfista cogió una ___ enorme.", "ola", "hola", "hoja", "olla", hint = "«ola» (del mar) y «hola» (saludo) suenan igual.")
        q(VOCABULARY, 5, 2, "¿Qué significa «reacio»?", "que no quiere hacer algo", "muy ilusionado", "muy cansado", "con prisa")
        q(VOCABULARY, 5, 3, "¿Qué palabra significa lo mismo que «valiente»?", "valeroso", "nervioso", "perezoso", "curioso")
        q(VOCABULARY, 5, 4, "«Estar en las nubes» significa...", "estar distraído", "tener sueño", "viajar en avión", "estar mojado")
        q(VOCABULARY, 6, 2, "¿Qué significa «efímero»?", "que dura poco", "que es enorme", "que brilla mucho", "que es muy antiguo")
        q(VOCABULARY, 6, 3, "«Más vale tarde que nunca» quiere decir...", "es mejor hacerlo tarde que no hacerlo", "hay que llegar siempre tarde", "nunca hay que esperar", "la noche es mejor que el día")
        q(VOCABULARY, 6, 4, "¿Qué palabra significa lo mismo que «perspicaz»?", "agudo", "torpe", "lento", "tímido")

        // ---------- Gramática ----------
        q(GRAMMAR, 1, 1, "¿Cuál es el plural de «flor»?", "flores", "flors", "flor", "floras")
        q(GRAMMAR, 1, 2, "¿Cuál es el femenino de «niño»?", "niña", "niñe", "niños", "niñito")
        q(GRAMMAR, 1, 3, "¿Qué palabra es el nombre de una persona?", "Lucía", "mesa", "correr", "azul", hint = "Los nombres de persona empiezan por mayúscula.")
        q(GRAMMAR, 2, 1, "Ella ___ al colegio todos los días.", "va", "voy", "van", "ir")
        q(GRAMMAR, 2, 2, "¿Qué palabra es un adjetivo?", "bonito", "correr", "mesa", "ayer", hint = "Los adjetivos dicen cómo es algo.")
        q(GRAMMAR, 2, 3, "¿Qué palabra es un verbo?", "saltar", "salto", "saltarín", "alto", hint = "Los verbos dicen acciones.")
        q(GRAMMAR, 3, 1, "Ellos ___ jugando al fútbol ahora.", "están", "está", "estoy", "estar")
        q(GRAMMAR, 3, 2, "Ayer nosotros ___ al parque.", "fuimos", "vamos", "iremos", "ir")
        q(GRAMMAR, 3, 3, "¿Qué palabra es un pronombre?", "nosotros", "casa", "saltar", "verde")
        q(GRAMMAR, 4, 2, "¿Cuál es el sujeto de «Mi perro come pienso»?", "Mi perro", "come", "pienso", "come pienso", hint = "El sujeto es quien hace la acción.")
        q(GRAMMAR, 4, 3, "¿Qué palabra es un adverbio?", "despacio", "lento", "lentitud", "lentos")
        q(GRAMMAR, 4, 4, "¿En qué tiempo está «comeremos»?", "futuro", "presente", "pasado", "infinitivo")
        q(GRAMMAR, 5, 2, "¿Qué palabra es una preposición?", "desde", "mesa", "azul", "correr")
        q(GRAMMAR, 5, 3, "¿Cuál es el superlativo de «grande»?", "grandísimo", "más grande", "grandote", "grandecito")
        q(GRAMMAR, 5, 4, "Yo ___ comido ya.", "he", "ha", "has", "han", hint = "Tiempo compuesto: haber + participio.")
        q(GRAMMAR, 6, 2, "Si yo ___ un pájaro, volaría.", "fuera", "soy", "era", "seré")
        q(GRAMMAR, 6, 3, "¿Qué frase está bien escrita?", "Hay un perro ahí.", "Ay un perro ahí.", "Hay un perro hay.", "Ahí un perro ay.")
        q(GRAMMAR, 6, 4, "En «Escribí una carta a mi abuela», «a mi abuela» es el...", "complemento indirecto", "complemento directo", "sujeto", "complemento circunstancial")
    }
}
