# Niveles Locos (mod de Fabric para Minecraft 1.21.1)

Arbol de habilidades por herramienta y armadura (pico, hacha, pala, espada, armadura).
Pulsa **B** en el juego para abrir el arbol. Los niveles llegan hasta el 200 y cada nivel cuesta 50 XP.

## Como conseguir el .jar (sin instalar nada, con GitHub)

1. Crea una cuenta gratis en https://github.com
2. Arriba a la derecha: **+ > New repository**. Ponle un nombre (por ejemplo `niveles-locos`) y pulsa **Create repository**.
3. Pulsa **uploading an existing file** y arrastra TODO el contenido de esta carpeta
   (las carpetas `src`, y los archivos `build.gradle`, `settings.gradle`, `gradle.properties`...).
   Pulsa **Commit changes**.
4. La carpeta oculta `.github` a veces no se sube con arrastrar. Para asegurarte:
   **Add file > Create new file**, en el nombre escribe exactamente `.github/workflows/build.yml`
   y pega dentro el contenido del archivo `.github/workflows/build.yml` de esta carpeta. Pulsa **Commit changes**.
5. Ve a la pestana **Actions**. Veras una ejecucion "Compilar mod" en marcha (tarda 3-6 minutos).
   - Si sale una **X roja**: pulsa en ella, abre el paso que fallo y copia el mensaje de error. Mandamelo y lo arreglo.
   - Si sale un **tick verde**: entra en esa ejecucion y abajo, en **Artifacts**, descarga `niveles-locos-mod`.
6. El zip descargado contiene `niveles-locos-1.0.0.jar`. Ese es el mod.

## Como instalarlo

1. Instala **Fabric Loader** para Minecraft 1.21.1 (https://fabricmc.net/use/installer/) y abre el juego una vez con el perfil de Fabric.
2. Descarga **Fabric API** para 1.21.1 (https://modrinth.com/mod/fabric-api).
3. Mete `fabric-api-....jar` y `niveles-locos-1.0.0.jar` en la carpeta `.minecraft/mods`.
4. Borra el data pack de Niveles Locos de tus mundos (ya no hace falta, el mod hace todo).
5. Entra en un mundo y pulsa **B**. La tecla se puede cambiar en Opciones > Controles > Niveles Locos.

## Probar rapido

Si eres operador (o tienes trucos activados): `/niveles xp pico 500` te da 500 de XP en el arbol del pico.
Los demas arboles: hacha, pala, espada, armadura.

## Notas

- Los datos se guardan en la carpeta del mundo, en `niveles_locos/`.
- En un servidor, el mod tiene que estar tambien en el servidor, y cada jugador lo necesita para ver el menu.
