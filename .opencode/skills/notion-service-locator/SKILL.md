---
name: notion-service-locator
description: Skill para localizar dinámicamente el mapa de servicios del proyecto y sus identificadores (IDs) en la base de datos de Notion, asegurando que el agente siempre trabaje con la información más reciente.
---
# Skill: Notion Service Locator

## Descripción
Esta skill está diseñada para recuperar dinámicamente el mapa de servicios del proyecto y sus respectivos identificadores (IDs) de la base de datos de Notion. Dado que los IDs pueden ser provisionales, esta skill asegura que el agente siempre trabaje con la información más reciente disponible en la base de datos.

## Estructura de Datos Crítica (Linked Databases)

**Importante:** Los servicios (como `DireccionService` o `PedidoService`) no contienen sus métodos directamente como texto en la página principal. En su lugar, contienen una **Base de Datos Enlazada (Linked Database)** bajo el encabezado `## Métodos - Servicio`.

Para obtener los métodos de un servicio:
1. Ejecuta `notion-fetch` sobre la página del servicio.
2. Identifica la URL de la base de datos enlazada dentro de la sección `## Métodos - Servicio`.
3. Realiza un `notion-fetch` o `notion-query-data-sources` sobre esa URL específica para listar los métodos.

## Flujo de Trabajo (Workflow)

1. **Identificación de la Base de Datos**:
   - Buscar el ID de la base de datos "Servicios Funkomania Backend".
   - ID esperado (referencia): `3faaa783-1458-807e-9619-fa4399b1f43a`.

2. **Extracción Dinámica de Servicios**:
   - Utilizar `notion-search` para localizar cada uno de los servicios críticos del proyecto:
     - AlertasStockService
     - AuthService
     - CarritoService
     - CategoriaService
     - DireccionAdminService
     - DireccionService
     - ListaDeseosService
     - MetodoPagoService
     - NotificacionService
     - PedidoAdminService
     - PedidoService
     - ProductoService
     - UsuarioService
   - Para cada servicio, extraer el ID único de Notion.

3. **Construcción del Mapa y Extracción de Métodos**:
   - Recopilar los nombres y los IDs obtenidos.
   - Para cada servicio identificado, localizar la URL de su base de datos de métodos interna.
   - Consultar dicha base de datos para obtener la lista de métodos disponibles.
   - Si un servicio no es encontrado en la búsqueda, marcarlo como "No encontrado" en el reporte.

4. **Salida**:
   - Generar un árbol de servicios formateado que incluya el ID de la base de datos, los IDs de cada servicio y la lista de sus métodos correspondientes.

## Instrucciones para el Agente
- Siempre que se te pida el contexto de los servicios o sus identificadores, invoca esta skill.
- No asumas IDs estáticos de `AGENTS.md` si la información está disponible a través de este proceso dinámico.
- Presenta la información final en formato de árbol.
