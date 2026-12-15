<div align="center">

  <p><strong>Andestral</strong></p>
  <p>Proyecto de GooServis. Descripción por definir.</p>

</div>

<hr>

## Plataforma

Base inicial preparada desde los moldes oficiales (repositorio `Moldes`): API Java - SpringBoot - Web - Default y aplicación Kotlin Multiplatform (Android, iOS, escritorio y web). La funcionalidad se definirá en el análisis del proyecto.

## Tecnología y estructura

- `API/Andestral`: backend y web. Spring Boot 4.1, Java 17, MariaDB, Flyway y empaquetado WAR para Tomcat 11. Puerto `8086` (`API/Andestral/opt/andestral/.env`).
- `APP/Andestral`: aplicación Kotlin Multiplatform con Compose Multiplatform (Android, iOS, escritorio y web). Una sola pantalla por defecto: `DefaultScreen` con su `DefaultViewModel`.
- `DOC`: documentación técnica.
- Paquete: `com.gooservis.andestral`.
- Keystore de cifrado: `C:/GooServis/Andestral/miKeystore.jks`, generado con Cifrador (alias `miAliasClave`). El archivo `.jks` no se versiona; guardar una copia fuera de la PC.

## Ejecutar

```powershell
cd API\Andestral
.\mvnw.cmd spring-boot:run
```

```shell
cd APP/Andestral
./gradlew :androidApp:assembleDebug
./gradlew :desktopApp:run
```

La dirección del servidor en la aplicación está en `APP/Andestral/shared/src/commonMain/kotlin/com/gooservis/andestral/di/Network.kt` (`BASE_URL_API1`).
