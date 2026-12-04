package dev.playkey.content

import dev.playkey.model.Skill.EARTH_AND_SPACE
import dev.playkey.model.Skill.GEOMETRY
import dev.playkey.model.Skill.HUMAN_BODY
import dev.playkey.model.Skill.NATURE
import dev.playkey.model.Skill.SOCIETY

/**
 * Geometry and science questions for each school year, from Infantil (0) to 6º (6),
 * following the topics listed in [Curriculum].
 */
internal object BilingualQuestions {
    private val built = BilingualListBuilder().apply {
        // ---------------- Geometry ----------------
        b(GEOMETRY, 0, 1, "Which shape is round? | circle | square | triangle | rectangle", "¿Qué figura es redonda? | el círculo | el cuadrado | el triángulo | el rectángulo")
        b(GEOMETRY, 0, 2, "How many sides does a triangle have? | 3 | 4 | 2 | 5", "¿Cuántos lados tiene un triángulo? | 3 | 4 | 2 | 5")
        b(GEOMETRY, 0, 3, "Which shape has 4 equal sides? | square | circle | triangle | oval", "¿Qué figura tiene 4 lados iguales? | el cuadrado | el círculo | el triángulo | el óvalo")
        b(GEOMETRY, 1, 1, "Which solid is shaped like a ball? | sphere | cube | cone | cylinder", "¿Qué cuerpo tiene forma de pelota? | la esfera | el cubo | el cono | el cilindro")
        b(GEOMETRY, 1, 2, "How many corners does a rectangle have? | 4 | 3 | 5 | 6", "¿Cuántas esquinas tiene un rectángulo? | 4 | 3 | 5 | 6")
        b(GEOMETRY, 1, 3, "A dice is shaped like a... | cube | sphere | cone | pyramid", "Un dado tiene forma de... | cubo | esfera | cono | pirámide")
        b(GEOMETRY, 2, 1, "How many sides does a pentagon have? | 5 | 6 | 4 | 8", "¿Cuántos lados tiene un pentágono? | 5 | 6 | 4 | 8")
        b(GEOMETRY, 2, 2, "A tin of tomatoes is shaped like a... | cylinder | cone | cube | sphere", "Una lata de tomate tiene forma de... | cilindro | cono | cubo | esfera")
        b(GEOMETRY, 2, 3, "Which line has no bends at all? | straight line | curved line | zigzag line | spiral", "¿Qué línea no tiene ninguna curva? | la recta | la curva | la quebrada | la espiral")
        b(GEOMETRY, 3, 1, "How many sides does a hexagon have? | 6 | 5 | 8 | 7", "¿Cuántos lados tiene un hexágono? | 6 | 5 | 8 | 7")
        b(GEOMETRY, 3, 2, "How many degrees is a right angle? | 90° | 45° | 180° | 360°", "¿Cuántos grados mide un ángulo recto? | 90° | 45° | 180° | 360°")
        b(GEOMETRY, 3, 3, "Two lines that never meet are... | parallel | perpendicular | curved | secant", "Dos rectas que nunca se cortan son... | paralelas | perpendiculares | curvas | secantes")
        b(GEOMETRY, 4, 2, "An angle smaller than a right angle is... | acute | obtuse | straight | full", "Un ángulo menor que un recto es... | agudo | obtuso | llano | completo")
        b(GEOMETRY, 4, 3, "A triangle with three equal sides is... | equilateral | isosceles | scalene | right-angled", "Un triángulo con los tres lados iguales es... | equilátero | isósceles | escaleno | rectángulo")
        b(GEOMETRY, 4, 4, "The distance from the centre of a circle to its edge is the... | radius | diameter | perimeter | chord", "La distancia del centro de la circunferencia a su borde es el... | radio | diámetro | perímetro | arco")
        b(GEOMETRY, 5, 2, "The diameter is ___ the radius. | twice | half | the same as | three times", "El diámetro es ___ el radio. | el doble que | la mitad que | igual que | el triple que")
        b(GEOMETRY, 5, 3, "The angles of a triangle add up to... | 180° | 90° | 360° | 270°", "Los ángulos de un triángulo suman... | 180° | 90° | 360° | 270°")
        b(GEOMETRY, 5, 4, "A quadrilateral with only one pair of parallel sides is a... | trapezium | square | rhombus | rectangle", "Un cuadrilátero con solo dos lados paralelos es un... | trapecio | cuadrado | rombo | rectángulo")
        b(GEOMETRY, 6, 2, "How many faces does a cube have? | 6 | 4 | 8 | 12", "¿Cuántas caras tiene un cubo? | 6 | 4 | 8 | 12")
        b(GEOMETRY, 6, 3, "How many edges does a cube have? | 12 | 6 | 8 | 10", "¿Cuántas aristas tiene un cubo? | 12 | 6 | 8 | 10")
        b(GEOMETRY, 6, 4, "Which solid has a square base and 4 triangular faces? | square pyramid | cube | triangular prism | cone", "¿Qué cuerpo tiene una base cuadrada y 4 caras triangulares? | la pirámide cuadrangular | el cubo | el prisma triangular | el cono")
        b(GEOMETRY, 6, 5, "The line around a circle is called the... | circumference | area | radius | diagonal", "La línea que rodea al círculo se llama... | circunferencia | área | radio | diagonal")

        // ---------------- Nature ----------------
        b(NATURE, 0, 1, "Which animal says 'moo'? | cow | dog | cat | duck", "¿Qué animal hace «muu»? | la vaca | el perro | el gato | el pato")
        b(NATURE, 0, 2, "Which animal lives in the water? | fish | cat | horse | hen", "¿Qué animal vive en el agua? | el pez | el gato | el caballo | la gallina")
        b(NATURE, 0, 3, "What do bees make? | honey | milk | wool | bread", "¿Qué fabrican las abejas? | miel | leche | lana | pan")
        b(NATURE, 1, 1, "What do plants need to grow? | light and water | only sand | darkness | plastic", "¿Qué necesitan las plantas para crecer? | luz y agua | solo arena | oscuridad | plástico")
        b(NATURE, 1, 2, "Which part of a plant is under the ground? | root | flower | leaf | fruit", "¿Qué parte de la planta está bajo tierra? | la raíz | la flor | la hoja | el fruto")
        b(NATURE, 1, 3, "Which one is a wild animal? | lion | dog | cat | hen", "¿Cuál es un animal salvaje? | el león | el perro | el gato | la gallina")
        b(NATURE, 2, 1, "Which animal hatches from an egg? | hen | cow | dog | horse", "¿Qué animal nace de un huevo? | la gallina | la vaca | el perro | el caballo")
        b(NATURE, 2, 2, "What do herbivores eat? | plants | meat | only fish | stones", "¿Qué comen los herbívoros? | plantas | carne | solo peces | piedras")
        b(NATURE, 2, 3, "A caterpillar turns into a... | butterfly | bee | spider | worm", "Una oruga se convierte en... | mariposa | abeja | araña | gusano")
        b(NATURE, 3, 1, "Which animal is an amphibian? | frog | snake | lizard | tortoise", "¿Qué animal es un anfibio? | la rana | la serpiente | el lagarto | la tortuga")
        b(NATURE, 3, 2, "Which animal is an invertebrate? | snail | dog | eagle | trout", "¿Qué animal es invertebrado? | el caracol | el perro | el águila | la trucha")
        b(NATURE, 3, 3, "Which animal is a mammal? | whale | shark | eagle | frog", "¿Qué animal es un mamífero? | la ballena | el tiburón | el águila | la rana")
        b(NATURE, 4, 2, "In a food chain, plants are... | producers | consumers | decomposers | predators", "En una cadena alimentaria, las plantas son... | productores | consumidores | descomponedores | depredadores")
        b(NATURE, 4, 3, "Living things and the place where they live form an... | ecosystem | organ | atom | island", "Los seres vivos y el lugar donde viven forman un... | ecosistema | órgano | átomo | continente")
        b(NATURE, 4, 4, "Which one is a mineral? | quartz | granite | soil | wood", "¿Cuál es un mineral? | el cuarzo | el granito | la tierra | la madera")
        b(NATURE, 5, 2, "How do plants make their food? | photosynthesis | digestion | evaporation | hibernation", "¿Cómo fabrican las plantas su alimento? | fotosíntesis | digestión | evaporación | hibernación")
        b(NATURE, 5, 3, "What is the smallest unit of a living thing? | the cell | the organ | the tissue | the bone", "¿Cuál es la unidad más pequeña de un ser vivo? | la célula | el órgano | el tejido | el hueso")
        b(NATURE, 5, 4, "Mushrooms belong to the kingdom of... | fungi | plants | animals | minerals", "Las setas pertenecen al reino de los... | hongos | plantas | animales | minerales")
        b(NATURE, 6, 2, "Which part of the cell holds the genetic information? | nucleus | membrane | cytoplasm | wall", "¿Qué parte de la célula guarda la información genética? | el núcleo | la membrana | el citoplasma | la pared")
        b(NATURE, 6, 3, "Cells that do the same job form a... | tissue | organ | system | species", "Las células que hacen el mismo trabajo forman un... | tejido | órgano | aparato | especie")
        b(NATURE, 6, 4, "What gas do plants release? | oxygen | carbon dioxide | helium | smoke", "¿Qué gas liberan las plantas? | oxígeno | dióxido de carbono | helio | humo")

        // ---------------- Human body ----------------
        b(HUMAN_BODY, 0, 1, "What do we use to see? | eyes | ears | nose | hands", "¿Con qué vemos? | con los ojos | con las orejas | con la nariz | con las manos")
        b(HUMAN_BODY, 0, 2, "What do we use to hear? | ears | eyes | mouth | feet", "¿Con qué oímos? | con las orejas | con los ojos | con la boca | con los pies")
        b(HUMAN_BODY, 0, 3, "What do we use to smell? | nose | eyes | knees | elbows", "¿Con qué olemos? | con la nariz | con los ojos | con las rodillas | con los codos")
        b(HUMAN_BODY, 1, 1, "How many senses do we have? | 5 | 3 | 7 | 10", "¿Cuántos sentidos tenemos? | 5 | 3 | 7 | 10")
        b(HUMAN_BODY, 1, 2, "What do we taste with? | tongue | ears | elbows | hair", "¿Con qué notamos el sabor? | con la lengua | con las orejas | con los codos | con el pelo")
        b(HUMAN_BODY, 1, 3, "Which food is the healthiest? | fruit | sweets | crisps | fizzy drinks", "¿Qué alimento es más sano? | la fruta | las chucherías | las patatas fritas | los refrescos")
        b(HUMAN_BODY, 2, 1, "What should you do before eating? | wash your hands | run | sleep | watch TV", "¿Qué debes hacer antes de comer? | lavarte las manos | correr | dormir | ver la tele")
        b(HUMAN_BODY, 2, 2, "Which organ pumps blood? | heart | lungs | brain | stomach", "¿Qué órgano bombea la sangre? | el corazón | los pulmones | el cerebro | el estómago")
        b(HUMAN_BODY, 2, 3, "We breathe with our... | lungs | heart | liver | bones", "Respiramos con los... | pulmones | riñones | huesos | dientes")
        b(HUMAN_BODY, 3, 1, "What moves our bones? | muscles | veins | nails | hair", "¿Qué mueve nuestros huesos? | los músculos | las venas | las uñas | el pelo")
        b(HUMAN_BODY, 3, 2, "What protects the brain? | the skull | the ribs | only the skin | the hair", "¿Qué protege al cerebro? | el cráneo | las costillas | solo la piel | el pelo")
        b(HUMAN_BODY, 3, 3, "Where two bones meet and bend is a... | joint | muscle | nail | vein", "Donde se unen dos huesos y se doblan hay una... | articulación | uña | vena | neurona")
        b(HUMAN_BODY, 4, 2, "Where does digestion start? | in the mouth | in the lungs | in the heart | in the feet", "¿Dónde empieza la digestión? | en la boca | en los pulmones | en el corazón | en los pies")
        b(HUMAN_BODY, 4, 3, "Where does oxygen pass into the blood? | lungs | stomach | kidneys | liver", "¿Dónde pasa el oxígeno a la sangre? | en los pulmones | en el estómago | en los riñones | en el hígado")
        b(HUMAN_BODY, 4, 4, "Which vessels carry blood away from the heart? | arteries | veins | nerves | bones", "¿Qué vasos llevan la sangre desde el corazón? | las arterias | las venas | los nervios | los huesos")
        b(HUMAN_BODY, 5, 2, "Which organ controls the whole body? | brain | liver | stomach | heart", "¿Qué órgano controla todo el cuerpo? | el cerebro | el hígado | el estómago | el corazón")
        b(HUMAN_BODY, 5, 3, "Which organs clean the blood and make urine? | kidneys | lungs | heart | stomach", "¿Qué órganos limpian la sangre y fabrican la orina? | los riñones | los pulmones | el corazón | el estómago")
        b(HUMAN_BODY, 5, 4, "Which blood cells fight infections? | white blood cells | red blood cells | platelets | plasma", "¿Qué células de la sangre combaten las infecciones? | los glóbulos blancos | los glóbulos rojos | las plaquetas | el plasma")
        b(HUMAN_BODY, 6, 2, "What is the largest organ of the body? | skin | liver | heart | brain", "¿Cuál es el órgano más grande del cuerpo? | la piel | el hígado | el corazón | el cerebro")
        b(HUMAN_BODY, 6, 3, "What do vaccines help us do? | defend against illnesses | grow taller | see better | run faster", "¿Para qué sirven las vacunas? | para defendernos de enfermedades | para crecer más | para ver mejor | para correr más")
        b(HUMAN_BODY, 6, 4, "Which cells carry messages through the nervous system? | neurons | red blood cells | fat cells | bone cells", "¿Qué células llevan mensajes por el sistema nervioso? | las neuronas | los glóbulos rojos | las células de grasa | las células del hueso")

        // ---------------- Earth, space and energy ----------------
        b(EARTH_AND_SPACE, 0, 1, "What gives us light during the day? | the Sun | the Moon | the stars | the clouds", "¿Qué nos da luz durante el día? | el Sol | la Luna | las estrellas | las nubes")
        b(EARTH_AND_SPACE, 0, 2, "When can we see the stars? | at night | in the morning | at noon | never", "¿Cuándo vemos las estrellas? | por la noche | por la mañana | al mediodía | nunca")
        b(EARTH_AND_SPACE, 0, 3, "What do we need when it rains? | an umbrella | sunglasses | a swimsuit | a fan", "¿Qué necesitamos cuando llueve? | un paraguas | gafas de sol | un bañador | un abanico")
        b(EARTH_AND_SPACE, 1, 1, "How many seasons are there? | 4 | 2 | 6 | 12", "¿Cuántas estaciones hay? | 4 | 2 | 6 | 12")
        b(EARTH_AND_SPACE, 1, 2, "Which season is the coldest? | winter | summer | spring | autumn", "¿Qué estación es la más fría? | el invierno | el verano | la primavera | el otoño")
        b(EARTH_AND_SPACE, 1, 3, "How many months are in a year? | 12 | 10 | 7 | 30", "¿Cuántos meses tiene un año? | 12 | 10 | 7 | 30")
        b(EARTH_AND_SPACE, 2, 1, "Which planet do we live on? | Earth | Mars | Venus | Jupiter", "¿En qué planeta vivimos? | la Tierra | Marte | Venus | Júpiter")
        b(EARTH_AND_SPACE, 2, 2, "Water turns into ice when it... | freezes | boils | melts | evaporates", "El agua se convierte en hielo cuando se... | congela | hierve | derrite | evapora")
        b(EARTH_AND_SPACE, 2, 3, "Water vapour is water as a... | gas | solid | liquid | rock", "El vapor es agua en estado... | gaseoso | sólido | líquido | rocoso")
        b(EARTH_AND_SPACE, 3, 1, "Which planet is called the Red Planet? | Mars | Venus | Saturn | Neptune", "¿Qué planeta es el planeta rojo? | Marte | Venus | Saturno | Neptuno")
        b(EARTH_AND_SPACE, 3, 2, "What is the biggest planet? | Jupiter | Earth | Mars | Mercury", "¿Cuál es el planeta más grande? | Júpiter | la Tierra | Marte | Mercurio")
        b(EARTH_AND_SPACE, 3, 3, "How long does Earth take to go around the Sun? | one year | one day | one month | one week", "¿Cuánto tarda la Tierra en dar la vuelta al Sol? | un año | un día | un mes | una semana")
        b(EARTH_AND_SPACE, 4, 2, "Which planet is closest to the Sun? | Mercury | Venus | Earth | Mars", "¿Qué planeta está más cerca del Sol? | Mercurio | Venus | la Tierra | Marte")
        b(EARTH_AND_SPACE, 4, 3, "What causes day and night? | Earth spinning on its axis | the Moon hiding the Sun | the clouds | Earth moving closer to the Sun", "¿Por qué hay día y noche? | porque la Tierra gira sobre sí misma | porque la Luna tapa el Sol | por las nubes | porque la Tierra se acerca al Sol")
        b(EARTH_AND_SPACE, 4, 4, "The layer of air around Earth is the... | atmosphere | crust | core | ocean", "La capa de aire que rodea la Tierra es la... | atmósfera | corteza | núcleo | hidrosfera")
        b(EARTH_AND_SPACE, 5, 2, "Which planet has big rings? | Saturn | Mars | Mercury | Venus", "¿Qué planeta tiene grandes anillos? | Saturno | Marte | Mercurio | Venus")
        b(EARTH_AND_SPACE, 5, 3, "Which force pulls things down to the ground? | gravity | magnetism | friction | electricity", "¿Qué fuerza atrae las cosas hacia el suelo? | la gravedad | el magnetismo | el rozamiento | la electricidad")
        b(EARTH_AND_SPACE, 5, 4, "Matter can be solid, liquid or... | gas | wood | light | sound", "La materia puede ser sólida, líquida o... | gaseosa | de madera | luminosa | sonora")
        b(EARTH_AND_SPACE, 6, 2, "Which energy source is renewable? | wind | coal | oil | natural gas", "¿Qué fuente de energía es renovable? | el viento | el carbón | el petróleo | el gas natural")
        b(EARTH_AND_SPACE, 6, 3, "A magnet attracts... | iron | wood | plastic | glass", "Un imán atrae... | el hierro | la madera | el plástico | el vidrio")
        b(EARTH_AND_SPACE, 6, 4, "Which material conducts electricity well? | copper | plastic | wood | rubber", "¿Qué material conduce bien la electricidad? | el cobre | el plástico | la madera | la goma")

        // ---------------- Society (Spanish school programme) ----------------
        b(SOCIETY, 1, 1, "Who puts out fires? | firefighter | baker | doctor | teacher", "¿Quién apaga los incendios? | el bombero | el panadero | el médico | el maestro")
        b(SOCIETY, 1, 2, "Who looks after sick people? | doctor | pilot | farmer | painter", "¿Quién cuida a las personas enfermas? | el médico | el piloto | el agricultor | el pintor")
        b(SOCIETY, 1, 3, "Your father's mother is your... | grandmother | aunt | sister | cousin", "La madre de tu padre es tu... | abuela | tía | hermana | prima")
        b(SOCIETY, 2, 1, "Which transport runs on rails? | train | bus | plane | ship", "¿Qué transporte va por raíles? | el tren | el autobús | el avión | el barco")
        b(SOCIETY, 2, 2, "Where can you borrow books? | library | bakery | bank | petrol station", "¿Dónde puedes coger libros prestados? | en la biblioteca | en la panadería | en el banco | en la gasolinera")
        b(SOCIETY, 2, 3, "Who governs a town? | the mayor | the king | the teacher | the doctor", "¿Quién gobierna un pueblo o ciudad? | el alcalde | el rey | el maestro | el médico")
        b(SOCIETY, 3, 1, "What is the capital of Spain? | Madrid | Barcelona | Seville | Valencia", "¿Cuál es la capital de España? | Madrid | Barcelona | Sevilla | Valencia")
        b(SOCIETY, 3, 2, "The time before writing was invented is called... | Prehistory | the Middle Ages | the Modern Age | today", "El tiempo antes de inventarse la escritura se llama... | Prehistoria | Edad Media | Edad Moderna | actualidad")
        b(SOCIETY, 3, 3, "How many autonomous communities does Spain have? | 17 | 50 | 10 | 20", "¿Cuántas comunidades autónomas tiene España? | 17 | 50 | 10 | 20")
        b(SOCIETY, 4, 2, "Who built the aqueduct of Segovia? | the Romans | the Egyptians | the Vikings | the Aztecs", "¿Quién construyó el acueducto de Segovia? | los romanos | los egipcios | los vikingos | los aztecas")
        b(SOCIETY, 4, 3, "Which sea is to the east of Spain? | the Mediterranean | the Cantabrian Sea | the North Sea | the Red Sea", "¿Qué mar está al este de España? | el Mediterráneo | el Cantábrico | el mar del Norte | el mar Rojo")
        b(SOCIETY, 4, 4, "What is the longest river that flows only through Spain? | Ebro | Guadalquivir | Júcar | Segura", "¿Cuál es el río más largo que discurre solo por España? | el Ebro | el Guadalquivir | el Júcar | el Segura")
        b(SOCIETY, 5, 2, "Castles and knights belong to... | the Middle Ages | Prehistory | ancient Rome | today", "Los castillos y los caballeros son de la... | Edad Media | Prehistoria | Roma antigua | actualidad")
        b(SOCIETY, 5, 3, "In which year was the Spanish Constitution approved? | 1978 | 1492 | 1812 | 2000", "¿En qué año se aprobó la Constitución española? | 1978 | 1492 | 1812 | 2000")
        b(SOCIETY, 5, 4, "What is the capital of France? | Paris | Rome | Berlin | Lisbon", "¿Cuál es la capital de Francia? | París | Roma | Berlín | Lisboa")
        b(SOCIETY, 6, 2, "Which currency is used in Spain today? | euro | peseta | dollar | pound", "¿Qué moneda se usa hoy en España? | el euro | la peseta | el dólar | la libra")
        b(SOCIETY, 6, 3, "In which year did Columbus reach America? | 1492 | 1789 | 1975 | 1212", "¿En qué año llegó Colón a América? | 1492 | 1789 | 1975 | 1212")
        b(SOCIETY, 6, 4, "How many countries are in the European Union? | 27 | 12 | 50 | 15", "¿Cuántos países forman la Unión Europea? | 27 | 12 | 50 | 15")
    }

    val english: List<dev.playkey.content.BankQuestion> = built.english.toList()
    val spanish: List<dev.playkey.content.BankQuestion> = built.spanish.toList()
}
