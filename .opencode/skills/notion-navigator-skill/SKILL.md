---
name: notion-navigator-skill
description: Skill para navegar eficientemente en Notion usando el MCP oficial, evitando saturar el contexto y sin perderse en el árbol de páginas.
---

# Skill: Navegación Eficiente en Notion (MCP Oficial)

## Objetivo
Localizar, leer y actualizar páginas de documentación técnica en Notion utilizando el MCP oficial (`notion`) sin perderse en el árbol de páginas ni saturar el contexto.

## Reglas de Navegación (Obligatorias)

1. **Nunca explores desde la raíz:**
   - Si el usuario indica un nombre de página o estado, usa `API-post-search` pasando únicamente **2 o 3 palabras clave** del título (ej. `"lista de deseos"` en lugar de la frase completa) y filtra por `filter: { "property": "object", "value": "page" }`.
   - Si conoces el ID de la base de datos padre (ej. tu tablero de Planificación de Tests), consulta directamente con `API-post-database-query` filtrando por la propiedad `Estado` = `"Planificando"` en lugar de usar `search`.

2. **Cómo leer el contenido real de una página:**
   - `API-retrieve-a-page` **NO devuelve el cuerpo del documento** (solo título y propiedades).
   - Para leer el código, descripción y escenarios de una página, debes llamar obligatoriamente a `API-get-block-children` pasando el `block_id` igual al `page_id` obtenido.
   - Si algún bloque tiene `has_children: true` (como listas anidados o toggles), vuelve a llamar a `API-get-block-children` con ese `block_id`.

3. **Cómo escribir la Tabla de Decisión sin romper formato:**
   - Para añadir la tabla de escenarios al final de la página, usa `API-patch-block-children` sobre el `page_id`.
   - Si vas a sustituir escenarios antiguos, primero elimina los bloques obsoletos con `API-delete-a-block` antes de insertar los nuevos.
   - Actualiza la propiedad de estado de la página usando `API-patch-page` (cambiando `Planificando` a `Pendiente de revisión`).

4. **Gestión de errores de navegación:**
   - Si `API-post-search` devuelve más de 3 resultados y no está claro cuál es, detente y muestra al usuario los títulos y sus `page_id` para que elija antes de seguir leyendo bloques.