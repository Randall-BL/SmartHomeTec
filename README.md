# SmartHome TEC

Plataforma de domótica con tres partes: una tienda de dispositivos inteligentes, la gestión de aposentos y dispositivos de cada cliente, y los reportes de consumo. Tiene web, API, base de datos y app móvil. Proyecto académico del Instituto Tecnológico de Costa Rica.

> Respaldo sin historial de commits del repositorio del equipo (privado).

## Arquitectura

| Parte | Tecnología | Carpeta |
|---|---|---|
| Base de datos | PostgreSQL: scripts DDL y DML, más un respaldo con `pg_dump` | `my-app/SQL/` |
| API REST | ASP.NET Core 8, Entity Framework Core (Npgsql) y Swagger; correo con MailKit y PDF con DinkToPdf e iTextSharp | `my-app/SmartHomeTecAPI/` |
| Web | Angular 18 con SSR y un servicio por módulo | `my-app/src/` |
| App Android | Kotlin, Jetpack Compose y MVVM (pantallas y ViewModels); SQLite local con su capa CRUD; consumo de la API con Retrofit | `SmartHomeApp/` |

La API maneja clientes, administradores, distribuidores, aposentos, dispositivos, pedidos, facturas, certificados de garantía e historial de consumo.

## Cómo ejecutarlo

1. Restaurar la base con `my-app/SQL/smarthometec.sql` en PostgreSQL y configurar `DefaultConnection` en la API.
2. API: `dotnet run` en `my-app/SmartHomeTecAPI`.
3. Web: `npm install` y `ng serve` en `my-app`.
4. App: abrir `SmartHomeApp` en Android Studio.

## Equipo

Randall Bryan Bolaños López (Randall-BL) y luisdi28. Randall hizo 24 de los 33 commits del repositorio original:
- la base de datos, los scripts DDL y DML, y la API;
- la conexión entre la API y la web;
- los dashboards;
- la gestión de la tienda con Excel y el cambio de distribuidores;
- el envío de pedidos y facturas por correo;
- la app móvil (transferencias e historial) y su conexión con la API.
