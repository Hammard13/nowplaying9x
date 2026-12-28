[English](README.md) | **Español**

# NowPlaying9x

Widget de Android con la pinta del **CD Player de Windows 9x**. Controla lo que esté sonando en el teléfono.

## Temas
Cada tema es un widget aparte.

### Tema Windows 98

<img src="docs/win98.png" width="420" alt="Windows 98">

### Tema Windows 98 Wine

<img src="docs/wine.png" width="420" alt="Windows 98 Wine">

### Tema Windows XP Luna

<img src="docs/xp.png" width="420" alt="Windows XP Luna">

### Tema XP Olive

<img src="docs/olive.png" width="420" alt="XP Olive">

### Tema XP Silver

<img src="docs/silver.png" width="420" alt="XP Silver">

### Cómo elegir el tema
El tema se escoge desde el menú de widgets, no dentro de la app:

1. Mantén presionado un espacio vacío de la pantalla de inicio.
2. Toca **Widgets** y abre **NowPlaying9x**.
3. Desliza hasta el tema que quieras y agrégalo.

Puedes tener varios temas a la vez. Para cambiar, quita el widget y agrega otro.

## Qué hace
- Carátula, artista y canción (texto pixelado en 98, Tahoma suavizada en XP)
- Botones de anterior, siguiente, play/pausa y stop
- El botón de maximizar abre los ajustes
- Minimizar, cerrar y grabar son decorativos

## Instalación
**Requiere Android 12 o superior.** Probado en un Samsung Galaxy A34 5G con Spotify y Resonous (cliente de Navidrome).

1. Descarga el APK desde [Releases](../../releases) e instálalo.
2. Abre la app y da acceso a las notificaciones. Si Android lo bloquea: info de la app, menú ⋮, "Permitir ajustes restringidos".
3. Agrega el widget. Si se ve recortado, hazlo de dos filas de alto.

En One UI las esquinas pueden verse redondeadas, porque el launcher las recorta.

<img src="docs/icon.png" width="140" alt="Icono de la app">

## Créditos
- Basado en [ex4dev/music-widget](https://github.com/ex4dev/music-widget). Todo el trabajo base es de sus autores.
- Cambios de este fork (diciembre 2026): diseño Win98, texto pixelado, controles por teclas multimedia e icono.
- Hecho con ayuda de [Claude](https://claude.ai) (Anthropic).
- [Fuente MS W98 UI](docs/fuente-MSW98UI.md): conversión de MS Sans Serif de Microsoft, por Lev Leontev y martyr.
- [Tahoma de Wine](docs/fuente-Tahoma-Wine.md) para los temas XP, bajo LGPL.
- El icono de CD y el estilo visual vienen de Windows 98 y XP y son de Microsoft. Este proyecto no está afiliado a Microsoft.

## Licencia
El código está bajo [GPL-3.0](LICENSE), igual que el original. La fuente y el icono no entran en esa licencia y pertenecen a sus dueños.
