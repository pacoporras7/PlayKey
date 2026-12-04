# PlayKey en tu iPhone (sin Mac)

Esta guía explica cómo instalar PlayKey en tu propio iPhone y comprobar que **bloquea de verdad** los juegos, TikTok, Instagram y las demás apps que elijas.

No hace falta tener un Mac: la app se compila en un Mac en la nube (GitHub Actions) y la instalas en el iPhone desde Windows.

## Cómo funciona el bloqueo en iPhone

PlayKey usa **Tiempo de uso**, la función oficial de Apple para el control parental (Family Controls).

1. En PlayKey, en **Padres → Bloquear este dispositivo**, das permiso a PlayKey con Face ID o con el código del iPhone.
2. Pulsas **Elegir qué se bloquea**. Se abre la lista de Apple y puedes marcar:
   - categorías enteras, como **Juegos**, **Redes sociales** o **Entretenimiento**;
   - apps sueltas, como TikTok, Instagram o YouTube.
3. Mientras el tiempo de juego está bloqueado, esas apps salen tapadas con la pantalla de PlayKey: "Tiempo de juego bloqueado. Abre PlayKey y haz un reto para desbloquearlo".
4. Cuando completas un reto, se destapan solas.
5. Cuando se acaba el tiempo ganado, vuelven a bloquearse **aunque PlayKey esté cerrada**.

Las llamadas, los mensajes, la cámara y el resto de apps siguen funcionando con normalidad.

## Lo que necesitas

| Qué | Para qué | Precio |
|---|---|---|
| iPhone con iOS 16 o posterior | probar la app | — |
| [Apple Developer Program](https://developer.apple.com/programs/) | sin esta cuenta, Apple no deja usar Tiempo de uso ni en pruebas | 99 $/año |
| Cuenta de [GitHub](https://github.com) | el Mac en la nube que compila la app | gratis |

## Paso 1. Hazte desarrollador de Apple

1. Entra en <https://developer.apple.com/programs/enroll/> con tu Apple ID.
2. Págalo. Apple tarda entre unas horas y un par de días en activarlo.
3. Cuando esté activo, apunta tu **Team ID**. Está en <https://developer.apple.com/account>, en el apartado **Membership details**. Es algo como `AB12CD34EF`.

## Paso 2. Pide el permiso de Tiempo de uso para distribuir (para TestFlight)

Para probar en **tu** iPhone (opción "device", paso 6) no hace falta esperar a este permiso.

Para usar **TestFlight** o la **App Store**, Apple tiene que aprobar el permiso *Family Controls (Distribution)*:

- Pídelo aquí: <https://developer.apple.com/contact/request/family-controls-distribution>
- Explica que PlayKey es una app de control parental que bloquea juegos y redes sociales hasta que el niño completa un reto educativo.
- Suele tardar de unos días a unas semanas.

## Paso 3. Registra tu iPhone

1. Busca el **UDID** de tu iPhone. Tienes dos formas:
   - Conéctalo al PC y abre la app **Dispositivos Apple** (o iTunes). Pulsa varias veces sobre el número de serie hasta que aparezca el UDID y cópialo.
   - O abre <https://udid.tech> desde el iPhone y sigue los pasos.
2. En <https://developer.apple.com/account/resources/devices/list>, pulsa **+**, ponle un nombre (por ejemplo, "iPhone de Samuel") y pega el UDID.

## Paso 4. Crea una clave para que GitHub pueda firmar la app

1. Entra en <https://appstoreconnect.apple.com> → **Usuarios y acceso** → **Integraciones** → **App Store Connect API**.
2. Crea una clave con el rol **Administrador**.
3. **Descarga el archivo `.p8`**. Solo se puede descargar una vez: guárdalo bien y no lo compartas.
4. Apunta el **Key ID** (el ID de la clave) y el **Issuer ID** (aparece arriba en esa página).

## Paso 5. Sube PlayKey a GitHub y añade los secretos

1. Crea un repositorio **privado** en GitHub y sube la carpeta del proyecto.
2. En el repositorio, ve a **Settings → Secrets and variables → Actions → New repository secret** y crea estos cinco secretos:

| Nombre | Valor |
|---|---|
| `APPLE_TEAM_ID` | tu Team ID (paso 1) |
| `APPLE_BUNDLE_ID` | un identificador único para tu app, por ejemplo `com.samuel.playkey` |
| `ASC_KEY_ID` | el Key ID (paso 4) |
| `ASC_ISSUER_ID` | el Issuer ID (paso 4) |
| `ASC_KEY_P8` | todo el texto del archivo `.p8`, abierto con el Bloc de notas |

## Paso 6. Compila la app en la nube

1. En GitHub, ve a **Actions → iPhone → Run workflow**.
2. Elige el destino:
   - **device**: crea un `.ipa` para tu iPhone registrado. Funciona ya, sin esperar a la aprobación de Apple.
   - **testflight**: la sube a TestFlight. Solo funciona cuando Apple haya aprobado el permiso del paso 2. Antes, crea la app en App Store Connect (**Apps → + → Nueva app**) con el mismo Bundle ID.
3. Tarda unos 15–20 minutos.
4. Con **device**, al terminar descarga el archivo **PlayKey-iPhone**, que está abajo en la página de la ejecución.

## Paso 7. Instala PlayKey en el iPhone

**Opción device** (el `.ipa` del paso 6):

1. Sube el `.ipa` a un servicio de instalación por enlace, como [Diawi](https://www.diawi.com) o [InstallOnAir](https://www.installonair.com). Te dan un enlace.
2. Abre ese enlace en **Safari del iPhone** y pulsa **Instalar**.
3. La primera vez, iOS pide activar el **Modo de desarrollador**: Ajustes → Privacidad y seguridad → Modo de desarrollador → activar. El iPhone se reinicia.
4. Cuando se reinicie, abre PlayKey.

**Opción TestFlight:** instala la app **TestFlight** desde la App Store. Te llega una invitación y desde ahí instalas PlayKey. Así se actualiza sola en cada compilación.

## Paso 8. Comprueba que bloquea

1. Abre PlayKey → **Padres** → apartado **Bloquear este dispositivo**.
2. Pulsa **Abrir ajustes** y acepta el permiso de Tiempo de uso con Face ID o el código. El indicador pasa a **Permiso concedido**.
3. Pulsa **Elegir qué se bloquea** y marca **Juegos** y **Redes sociales**, o TikTok, Instagram…
4. Activa **Activar bloqueo del dispositivo** y pulsa **Bloquear ahora**.
5. Sal de PlayKey y abre TikTok o un juego: debe aparecer la pantalla morada de PlayKey.
6. Vuelve a PlayKey y haz un reto: al aprobarlo, las apps se desbloquean.
7. Para probar que se vuelve a bloquear, pulsa **Dar 15 min** y espera. Pasados los 15 minutos, aunque PlayKey esté cerrada, las apps vuelven a salir tapadas.

## Limitaciones que conviene saber

- En esta versión el permiso es de tipo **individual**, pensado para probar en tu propio iPhone. Desde **Ajustes → Tiempo de uso** se puede quitar.
- Para el móvil de un niño de verdad, lo ideal es el modo **En familia**: el permiso lo da el adulto desde su propio iPhone y el niño no puede quitarlo. Es un cambio pequeño en `ScreenTimeGate.swift` (`.individual` → `.child`).
- Apple no deja a las apps ver los nombres de lo que eliges. Por eso PlayKey muestra cuántas apps y categorías se bloquean, no cuáles.
- Esta parte no se ha podido compilar en Windows. La comprobación automática **check** del paso 6 lo compila en el Mac de la nube. Si da algún error, copia el mensaje y se corrige.

## Archivos de iPhone

| Archivo | Qué hace |
|---|---|
| `iosApp/iosApp/ScreenTimeGate.swift` | Conecta PlayKey con Tiempo de uso: permiso, lista de Apple, bloquear y desbloquear |
| `iosApp/Shared/ShieldStore.swift` | Guarda qué se bloquea y aplica el bloqueo. Lo usan la app y la extensión |
| `iosApp/PlayKeyMonitor/` | Extensión que iOS despierta cuando se acaba el tiempo, para volver a bloquear |
| `iosApp/PlayKeyShield/` | La pantalla de PlayKey que tapa las apps bloqueadas |
| `iosApp/project.yml` | Describe el proyecto de Xcode. Se genera con `xcodegen generate` |
| `.github/workflows/ios.yml` | Compila, firma y entrega la app desde un Mac en la nube |
