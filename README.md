# Iteración 0

## KYU: estrategias de despacho como plugins

`KyuFactory` arma la `KYU`: lee la configuración, descubre las estrategias
(`EstrategiaDiscoverer`, que carga por reflexión las clases del directorio de
plugins), elige una (`SelectorEstrategia`) y se la inyecta al
`CoordinadorDespacho`. El core solo conoce la interfaz `EstrategiaDespacho`.

- `src/main/java/pp2/kyu`: el core de KYU.
- `src/plugins/java`: las estrategias (`EstrategiaFIFO`, `EstrategiaConConfirmacion`),
  **sin package** porque el `EstrategiaDiscoverer` las carga por nombre simple. No son parte de
  `main`: las compilan las tareas de Gradle `compilarEstrategias` (hacia `plugins/`, que
  es lo que usa la aplicación) y `compilarFixture*` (hacia los fixtures de los tests).
- `src/main/resources/config.properties`: `discoveryPath` (dónde buscar) y `estrategia`
  (cuál usar). Una ruta relativa se interpreta respecto de la carpeta del archivo.
- Para agregar una estrategia: una clase sin package que implemente `EstrategiaDespacho`
  en `src/plugins/java`, sumarla a la lista `todas` del `build.gradle`, y poner su
  `getNombre()` en `estrategia`.

Antes de ejecutar la aplicación desde el IDE hay que correr `gradlew build` (o
`gradlew compilarEstrategias`) para que exista `plugins/`.

## Renombrar el proyecto

Al renombrar el proyecto hay que cambiar:
- [ ] .externalToolBuilders/Copy class files.launch/{MAPPED_RESOURCE_PATHS, PROJECT_ATTR, ATTR_LOCATION}
- [ ] .project/name
- [ ] ant.xml/project name
- [ ] build.gradle/publications/artifactId
- [ ] settings.gradle/rootProject.name
