> [!NOTE] Aviso para Agente
> EL AGENTE NO DEBE LEER ESTE CONTENIDO

## Plantilla de prompt:

### Planificacion Notion a Markdown
```
Consulta la planificación de los metodos de @src/main/java/tfg/funkomania/funkomania_api/services/ProductoService.java y @src/main/java/tfg/funkomania/funkomania_api/services/ProductoServiceImpl.java en la pagina con enlace `https://app.notion.com/p/ProductoService-3feaa783145880bebd2bd9923c22e1a0?source=copy_link` en Notion.

1. Genera en el directorio @docs/qa/1-unit-services\ un nuevo directorio con el nombre del servicio (NO LA IMPLEMENTACION).
2. Dentro de la carpeta debes crear un fichero markdown por cada metodo que existe en el servicio. 
3. Como resultado, el contenido del metodo de Notion debe ser identico en estructura y su contenido al fichero markdown. Para evitar fallos en la generacion corrige estilos incompatibles para mantener coherencia visual.

Utiliza la skill @notion-service-locator para facilitar la busqueda. 
```

### Desarrollo de escenarios de pruebas unitarias
```
El directorio @docs/qa/1-unit-services/[servicio]\ contiene los metodos del servicio pendiente de finalizar su planificación.

Debes analizar cada uno de los metodos y utilizar @planificar-pruebas-skill generar los escenarios pendiente de desarrollar.
```
El directorio @docs/qa/1-unit-services/PedidoService\ contiene los metodos del servicio pendiente de finalizar su planificación.

Debes analizar el metodo y generar los escenarios de pendiente de desarrollar.

Utiliza @planificar-pruebas-skill para este trabajo. 
```

## UsuarioService
```
Consulta la planificación de los metodos de @src/main/java/tfg/funkomania/funkomania_api/services/UsuarioService.java / @src/main/java/tfg/funkomania/funkomania_api/services/UsuarioServiceImpl.java en Notion a traves del acceso directo  https://app.notion.com/p/UsuarioService-3feaa783145880a0af24c519dfdf93fb?source=copy_link y guarda cada planificación en ficheros markdown en la carpeta @docs/qa/1-unit-services\ y corrige estilos incompatibles para mantener coherencia visual.
```

## ListaDeseosService
```
Genera los tests unitarios del servicio ListaDeseosService siguiendo la planficación dentro de @docs/qa/1-unit-services/ListaDeseosService\ 

Utiliza la Skill @test-generation-skill y consulta @AGENTS.md .
```

## PedidoService
```
Genera los tests unitarios del servicio PedidoService siguiendo la planficación dentro de @docs/qa/1-unit-services/PedidoService\ 

Utiliza la Skill @test-generation-skill para recibir instrucciones de como crear los tests y consulta @AGENTS.md para contexto del proyecto. 

Si existe alguna duda realiza preguntas.
```

```txt
Genera las pruebas unitarias del servicio PedidoService siguiendo la planficación dentro de los documentos en @docs/qa/1-unit-services/PedidoService\ . Los ficheros originales son @src/main/java/tfg/funkomania/funkomania_api/services/PedidoService.java y @src/main/java/tfg/funkomania/funkomania_api/services/PedidoServiceImpl.java . PedidoServiceImpl contiene la interfaz PedidoAdminService que NO DEBES DESARROLLAR.

Utiliza la Skill @test-generation-skill como guia para la generación de las pruebas y consulta @AGENTS.md para obtener contexto del proyecto. 

Instrucciones adicionales:
- Utiliza NestedClass para agrupar los escenarios de cada metodo y evitar problemas por duplicidad de nombres.
- Genera el código base del fichero de pruebas sin generar pruebas. Añade mocks y configuraciones mientras cuando lo requieras.
- Para evitar llenar el contexto enfocate en generar las pruebas de los escenarios de un metodo, compruebas que las pruebas pases correctamente y despues pasas a los siguientes escenarios de otro metodo.
- Si cometes un error varias veces, no te equivoques en bucle, pregunta por una solucion.
```