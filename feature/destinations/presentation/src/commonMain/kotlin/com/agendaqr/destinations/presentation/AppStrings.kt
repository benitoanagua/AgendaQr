package com.agendaqr.destinations.presentation

/**
 * copy centralizado de la app (UI en español).
 *
 * El texto es copy CONGELADO de la spec UX (docs/04-ux): este objeto
 * no cambia una sola palabra, solo la centraliza para mantener una
 * única fuente de copy y preparar i18n sin tocar las pantallas.
 * Las plantillas con interpolación ($…) permanecen en sus call-sites
 * porque su valor es dinámico.
 *
 * DECISIÓN: se evaluó migrar a composeResources/values/strings.xml
 * para i18n automático; se queda el objeto centralizado porque (1)
 * strings.xml exige regenerar los accessors por módulo y trasladar
 * también los androidMain/iosMain actuales, y (2) el copy está
 * congelado (no hay i18n en V1). La migración queda registrada como
 * paso previo obligatorio cuando V2 necesite idiomas.
 */
internal object AppStrings {
    val MonthNames = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
    val WeekdaysShort = listOf("domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado")
    val MesAnterior = "Mes anterior"
    val MesSiguiente = "Mes siguiente"
    val Minutos = "Minutos"
    val HoraInvalida = "Introduce una hora entre 00:00 y 23:59"
    val AbriendoComprobante = "Abriendo comprobante…"
    val attachReceiptNow = "Adjuntar comprobante"
    val AgendaQr = "Agenda QR"
    val Patrones = "Patrones"
    // S01: sección de entradas recientes y tile vivo.
    val Recientes = "Recientes"
    val emptyDestinationsHint = "Agrega tu primer QR para empezar."
    val associateToExistingOperation = "Asociar a actividad existente"
    val Anadir = "Añadir"
    val searchIntroHint = "Busca QR, actividades, contextos o comprobantes."
    /** Etiquetas de tipo y procedencia (antes literales en código). */
    val TipoContexto = "Contexto"
    val TipoQr = "QR"
    val TipoActividad = "Actividad"
    val TipoComprobante = "Comprobante"
    val ProcedenciaEnviado = "Enviado"
    val ProcedenciaRecibido = "Recibido"
    val ProcedenciaDesconocida = "Origen desconocido"
    val BuscandoEnAgendaQr = "Buscando en Agenda QR…"
    val Buscar = "Buscar"
    val searchPlaceholder = "QR, actividades y más"
    val BuscarEnAgendaQr = "Buscar en Agenda QR"
    val BuscarOperaciones = "Buscar actividades"
    val changeOperationWithReceipts = "Cambiar actividad con comprobantes"
    val Cancelar = "Cancelar"
    val CargandoContextos = "Cargando contextos…"
    val CargandoContexto = "Cargando contexto…"
    val Categoria = "Categoría"
    val Cerrar = "Cerrar"
    val CerrarSesion = "Cerrar sesión"
    val Cobro = "Cobro"
    val shareFromAnotherAppHint = "Comparte una imagen o PDF con Agenda QR desde otra app."
    val Compartir = "Compartir"
    val Comprobante = "Comprobante"
    val Pagina = "Página"
    val receiptReceivedTitle = "Comprobante recibido"
    val Comprobante2 = "Comprobante · "
    val ComprobantesSinAsociar = "Comprobantes sin asociar"
    val Comprobantes = "Comprobantes"
    /** Enlace para asociar un comprobante desde el detalle de una actividad. */
    val AsociarComprobante = "Asociar comprobante"
    val Concepto = "Concepto: "
    val Contextos = "Contextos"
    val Contrasena = "Contraseña"
    val Correo = "Correo"
    val CrearCuenta = "Crear cuenta"
    val createOperationFromThis = "Crear nueva actividad con esto"
    val Camara = "Cámara"
    val Desasociar = "Desasociar"
    val Descartar = "Descartar"
    // copy que el DS exige al llamador (core/ui no hardcodea copy).
    val Mas = "Más"
    val CargarMas = "Cargar más"
    val NoHayMasElementos = "No hay más elementos"
    val Cargando = "Cargando…"
    val DestinoNoEncontrado = "QR no encontrado"
    val CrearDestino = "Crear destino"
    val EditarDestino = "Editar destino"
    val Inicio = "Inicio"
    val Detalle = "Detalle"
    val EditaElDestinoParaImportar = "Edita el QR para importar un código válido."
    val Editar = "Editar"
    val EditarQr = "Editar QR"
    val ElementoExistente = "Elemento existente"
    val ElementosQueNecesitanRevision = "Elementos que necesitan revisión"
    val Eliminar = "Eliminar"
    val EliminarComprobante = "Eliminar comprobante"
    val EliminarDestino = "Eliminar QR"
    val EliminarOperacion = "Eliminar actividad"
    /** Etiqueta de la fila de meta que informa del QR de destino vinculado a la actividad. */
    val DestinoVinculado = "Destino vinculado"
    /** Modo selección por lote (G3 / ADR-0034). */
    val CerrarSeleccion = "Cerrar selección"
    val SeleccionarTodo = "Seleccionar todo"
    val SeleccionarComprobante = "Seleccionar comprobante"
    val SeleccionarOperacion = "Seleccionar actividad"
    val SeleccionarDestino = "Seleccionar destino"
    val SeleccionarNinguno = "Seleccionar ninguno"
    val Seleccionados = "seleccionados"
    val OperacionSingular = "actividad"
    val OperacionesPlural = "actividades"
    /** Plurales propios de destino (D4: el borrado por lote de destinos ya no
     *  reusa las cadenas de "operación"). */
    val DestinoSingular = "destino"
    val DestinosPlural = "destinos"
    val ComprobanteSingular = "comprobante"
    val ComprobantesPlural = "comprobantes"
    val EncuadreElCodigoQr = "Encuadra el código QR" // ADR-0008: tuteo (antes "Encuadre")
    val irreversibleActionWarning = "Esta acción no se puede deshacer."
    val sensitiveChangeWarning = "Esta actividad tiene comprobantes; no se modificarán."
    val analyzingReceipt = "Estamos analizando el comprobante."
    val FaltaElCodigoQrUsa = "Falta el código QR: usa Cámara o Galería"
    val Fecha = "Fecha"
    val Hora = "Hora"
    val FechaDesconocida = "Fecha desconocida"
    /** Atajos del selector de fecha del editor. */
    val Hoy = "Hoy"
    val Ayer = "Ayer"
    val Manana = "Mañana"
    val Ahora = "Ahora"
    val MenosUnaHora = "-1h"
    val MasUnaHora = "+1h"
    /** Confirmar del selector de fecha/hora (sin defaults hardcodeados). */
    val Elegir = "Elegir"
    /** Error en vivo del importe: validación real. */
    val ImporteInvalido = "Usa solo números y un decimal"
    val Identidad = "Identidad"
    /** Monedas del editor: lista de presentación. */
    val MonedaBob = "BOB"
    val MonedaUsd = "USD"
    val MonedaOtra = "Otra…"
    /** Etiqueta del campo libre cuando la moneda es "Otra…" (código ISO). */
    val CodigoMoneda = "Código de moneda"
    /** Confirmación de descarte del editor. */
    val DescartarCambios = "¿Descartar cambios?"
    val DescartarCambiosMensaje = "Si sales ahora, se perderán los cambios."
    val SeguirEditando = "Seguir editando"
    /** Divulgación progresiva del editor. */
    val MasDetalles = "Más detalles"
    /** S02 V1.2: acción única de galería con selección múltiple. */
    val ElegirDeLaGaleria = "Elegir de la galería"
    /** S12 Idle: acción para elegir un lote de imágenes. */
    val ElegirImagenes = "Elegir imágenes"
    /** S02 V1.2: PDF opcional (solo donde la plataforma lo soporta). */
    val ElegirArchivoPdf = "Elegir archivo (PDF)"
    val batchSavedKeepReviewNotice = "Guardado. Los elementos pendientes conservan su revisión."
    val savingRecognizedItems = "Guardando elementos reconocidos…"
    val Guardar = "Guardar"
    val GuardarCambio = "Guardar cambio"
    val GuardarCambios = "Guardar cambios"
    val GuardarDeTodosModos = "Guardar de todos modos"
    val GuardarReconocidos = "Guardar reconocidos"
    /** Guardar un comprobante sin asociarlo a ninguna actividad. */
    val GuardarSinAsociar = "Guardar sin asociar"
    val IniciaSesionParaAccederA = "Inicia sesión para acceder a tu agenda."
    val IniciarSesion = "Iniciar sesión"
    val operationKeptOnReceiptDelete = "La actividad asociada se conservará."
    val LasOperacionesCandidatasYaNo = "Las actividades candidatas ya no están disponibles."
    val Limpiar = "Limpiar"
    val LosContextosAgrupanTusQr = "Los contextos agrupan tus QR y actividades."
    val Moneda = "Moneda: "
    /** Marcador discreto de opcionalidad junto a la etiqueta del campo
     *  (un solo patrón del DS; nunca "(opcional)" dentro del label). */
    val Opcional = "Opcional"
    /** Etiquetas de campo del editor (misma familia que LabelMoneda). */
    val LabelMonto = "Monto"
    val MostrarQr = "Mostrar QR"
    val noAutomaticMatch = "Sin coincidencia automática. Elige una actividad."
    val NoHayQrParaRevisar = "No hay QR para revisar"
    val noUnassociatedReceipts = "No hay comprobantes sin asociar"
    val noOperationsAvailable = "No hay actividades disponibles."
    val NoPudimosMostrarElElemento = "No pudimos mostrar el elemento existente."
    val NoSePudoAbrirEl = "No se pudo abrir el comprobante"
    val Nombre = "Nombre"
    val Nota = "Nota"
    val Nota2 = "Nota: "
    val Operaciones = "Actividades"
    val OperacionNoEncontrada = "Actividad no encontrada"
    val Origen = "Origen: "
    val OrigenDelCodigo = "Origen del código"
    val Pago = "Pago"
    val PersonaOEntidad = "Persona o entidad: "
    val PruebaConOtraPalabraO = "Prueba con otra palabra o revisa la ortografía."
    val PudoHaberSidoEliminada = "Pudo haber sido eliminada."
    val PudoHaberSidoEliminadoEn = "Pudo haber sido eliminado en otro dispositivo."
    val Qr = "QR"
    val QrSinContenido = "QR sin contenido"
    /** Estado explícito cuando el QR almacenado no puede mostrarse como imagen. */
    val QrNoSePudoMostrar = "No se pudo mostrar el código"
    val Reintentar = "REINTENTAR"
    val ReintentarAhora = "Reintentar ahora"
    val ReintentarClasificacion = "Reintentar clasificación"
    val ResultadoDeImportacion = "Resultado de importación"
    val RevisarImportacion = "Revisar importación"
    val SinElementosParaRevisar = "Sin elementos para revisar"
    val ElementosARevisar = "Elementos a revisar"
    val RevisarQr = "Revisar QR"
    val SeleccionarContexto = "Seleccionar contexto"
    val SinComprobanteAdjunto = "Sin comprobante adjunto"
    /** Indicador compacto de sin conexión (chip del AppStatusHost, §12 V1.4). */
    val SinConexion = "Sin conexión"
    val SinContextos = "Sin contextos"
    val SinContextosDisponibles = "Sin contextos disponibles."
    val SinResultados = "Sin resultados"
    val Resultados = "resultados"
    val NoSeEncontraronResultados = "No se encontraron resultados"
    val TraeAAgendaQrAlgo = "Trae a Agenda QR algo que ya tienes."
    val TraeVariosElementosAAgenda = "Trae varios elementos a Agenda QR."
    val VerBandejaDeRespaldos = "Ver bandeja de respaldos"
    val VerExistente = "Ver existente"
    val Volver = "Volver"
    val VolverALaLista = "Volver a la lista"
    val VolverAResultado = "Volver a resultado"
    val VuelveEImportaDesdeCamara = "Vuelve e importa desde Cámara o Galería."
    val DestinationRouteTransition = "destination_route_transition"
    // transición entre superficies (AppRoute) del stack raíz.
    val SurfaceRouteTransition = "surface_route_transition"
    val QrSinNombre = "QR sin nombre"
    val SinNombre = "Sin nombre"
    /** Monto vacío en texto de detalle/compartir de una actividad. */
    val SinMonto = "sin monto"
    /** Monto vacío en CompactUi de fila/lista (signo constante). */
    val SinMontoCorto = "—"
    /** ¿A cuál corresponde? — título del selector S11 con varias candidatas. */
    val ACualCorresponde = "¿A cuál corresponde?"
    /** Nombre visible de un elemento de importación con archivo conocido. */
    val ArchivoPrefijo = "Archivo: "
    /** Nombre visible de un elemento de importación sin extensión conocida. */
    val ElementoImportado = "Elemento importado"
    /** S09: conteo singular. */
    val UnQrListoParaGuardar = "1 QR listo para guardar"
    /** S09: conteo plural (se concatena al número). */
    val QrListosParaGuardarSufijo = " QR listos para guardar"
    /** S09: guardar varios a la vez. */
    val GuardarTodo = "Guardar todo"
    val VerMas = "Ver más"
    val Reconocidos = "Reconocidos"
    val Reconocido = "Reconocido"
    val PosiblesDuplicados = "Posibles duplicados"
    val PosibleDuplicado = "Posible duplicado"
    val PendientesDeRevision = "Pendientes de revisión"
    val PendienteDeRevision = "Pendiente de revisión"
    val CrearContexto = "Crear contexto"
    val Crear = "Crear"
    val QuitarContexto = "Quitar contexto"
    val ElNombreEsObligatorio = "El nombre es obligatorio"
    /** Selector de contexto: titular y sección de existentes. */
    val ElegirContexto = "Elegir contexto"
    val ContextosExistentes = "Contextos existentes"
    /** Etiquetas de campo del formulario de contexto/destino. */
    val LabelNombre = "Nombre"
    val LabelNota = "Nota"
    val Contexto = "Contexto"
    /** Destino sin contexto asociado. */
    val SinContexto = "Sin contexto"
    /** Acción de marcar como favorito. */
    val MarcarComoFavorito = "Marcar como favorito"
    val TuInformacionEstaGuardadaEnElDispositivo = "Tu información está guardada en el dispositivo."
    val ComprobanteDuplicado = "Comprobante duplicado"
    val duplicateReceiptWarningPrefix = "Parece que este comprobante ya está guardado.\nArchivo: "
    val incomingReceiptExplanationPrefix = "Se guardará en tu bandeja de respaldos sin asociar.\nArchivo: "
    val Guardando = "Guardando…"
    // validación de auth + estado ocupado.
    val IngresaUnCorreoValido = "Ingresa un correo válido"
    // literales que esquivaban la regla D2 dentro de expresiones.
    // permiso de cámara y lectura de QR.
    val AbrirAjustes = "Abrir ajustes"
    val PermisoCamaraContexto = "Usamos la cámara solo para escanear códigos QR."
    val CodigoQrDetectado = "Código QR detectado"
    // anuncios accesibles de estado (por evento).
    val SincronizacionCompletada = "Sincronización completada"
    val Eliminado = "Eliminado"
    val GuardadoOk = "Guardado"
    val guardadoParcial = "Guardado parcialmente"
    val noSeGuardóNada = "No se pudo guardar ningún elemento"
    val reintentarGuardado = "Reintentar guardado"
    /** Confirmación de descarte de un pendiente SIN clasificar (pérdida de contenido retenido). */
    val descartarElementoWarning = "Sin guardar: si lo descartas, tendrás que importarlo."
    /** Etiqueta específica de la confirmación (difiere de la acción de fila «Descartar»). */
    val descartarElementoConfirmar = "Descartar elemento"
    val Minimo6Caracteres = "Mínimo 6 caracteres"
    /** Mostrar/ocultar contraseña (descripción accesible del botón). */
    val Mostrar = "Mostrar"
    val Ocultar = "Ocultar"
    val IniciandoSesion = "Iniciando sesión…"
    /** Confirmación tras registro cuando el proveedor exige verificar el correo. */
    val RevisaTuCorreoParaConfirmar = "Revisa tu correo para confirmar tu cuenta."
    val AsociarAhora = "Asociar ahora"
    val AunNoHayOperaciones = "Aún no hay actividades"
    val AunNoHayComprobantes = "Aún no hay comprobantes"
    /** Encabezado de la sección de últimas actividades del detalle de destino. */
    val UltimasActividades = "Últimas actividades"
    val comprobantesEnContextoHint = "Los comprobantes vinculados a este contexto aparecen aquí."
    val NoHayCoincidencias = "No hay coincidencias"
    val registerFirstPaymentHint = "Registra tu primer pago o cobro."
    val tryAnotherSearchHint = "Prueba con otra búsqueda."
    val RegistrarOperacion = "Registrar actividad"
    val LimpiarBusqueda = "Limpiar búsqueda"
    val singleMatchTitle = "Parece corresponder a"
    val noMatchTitle = "No encontramos coincidencia"
    val QrImportado = "QR importado"
    val ComprobanteNoEncontrado = "Comprobante no encontrado"
    val Favorito = "Favorito"
    val Favoritos = "Favoritos"
    /** S12: descripciones honestas de cada pendiente (guía de voz). */
    val elementoYaGuardado = "Parece que este elemento ya está guardado."
    val elementoSinClasificar = "No pudimos clasificar este elemento."
    val elementoPendienteRevision = "Elemento pendiente de revisión."
    val QuitarFavorito = "Quitar favorito"
    val MarcarFavorito = "Marcar favorito"
    val SeccionComprobantes = "Comprobantes"
    val SectionCountOpen = " ("
    val SectionCountClose = ")"
    val CtxPrefix = "Ctx "
    val UnknownMarker = "?"
    val checkMark = "✓ "
    val dupMark = "! "
    val pendingMark = "? "
    val PdfAdjuntoSinVistaPrevia = "PDF adjunto (sin vista previa)"
    val VistaPreviaNoDisponible = "Vista previa no disponible"
    /** Subtítulo de fila para destinos sin nombre: origen "creado" + fecha. */
    val AnadidoEl = "Añadido el "
    /** Subtítulo de fila para destinos importados: origen "importado" + fecha. */
    val ImportadoEl = "Importado el "
    val Contenido = "Contenido"
    val ContenidoQR = "Contenido del QR"
    val EditarOperacion = "Editar actividad"
    val AunNoHayDestinos = "Aún no hay QR"
    val NoSeEncontraronDestinos = "No se encontraron QR"
    val PruebaConOtraBusquedaOLimpia = "Prueba con otra búsqueda o limpia los filtros."
    val ParaContextoElegido = "Para: "
    val ParaElegirContexto = "Para: elegir contexto"
    val ContextoGenerico = "Contexto"
    // ------------------------------------------------------------------
    // Jerarquía financiera de Actividades y metadatos de detalle
    // (patrón de apps financieras de consumo).
    // ------------------------------------------------------------------
    /** Filtro de tipo del historial: todas las actividades. */
    val Todos = "Todos"
    /** Encabezado del grupo de datos principales del editor (S07). */
    val DetallesDeLaActividad = "Detalles de la actividad"
    /** Encabezado del grupo de notas del editor (S07). */
    val Notas = "Notas"
    /** Rótulos de sección de los grupos del editor (S07). */
    val FechaYHora = "Fecha y hora"
    /** Metadatos: etiquetas cortas sin puntuación (fila compacta). */
    val LabelPersonaOEntidad = "Persona o entidad"
    val LabelMoneda = "Moneda"
    val LabelConcepto = "Concepto"
    /** Signo direccional del monto: cobro = entrada (+), pago = salida (−). */
    val SignoCobro = "+"
    val SignoPago = "−"
    // ------------------------------------------------------------------
    // Reaseguro y estados de apps de consumo.
    // ------------------------------------------------------------------
    /** Píldora de reaseguro local-first (S01, siempre cierta). */
    val GuardadoEnTuTelefono = "Guardado en tu teléfono"
    val VerTodo = "Ver todo"
    val DisponibilidadTotal = "Disponibilidad total"
    val AbrirLaCamara = "Abrir la cámara"
    val RegistrarPago = "Registrar pago"
    val CargarActividad = "Cargar actividad"
    val QueQuieresAnadir = "¿Qué quieres añadir?"
    /** Hub de Inicio: traer un QR a S02. */
    val TraerQr = "Traer un QR"
    val PuedesSinContexto = "Puedes registrar sin asociar un contexto"
    /** Detalle de actividad: caja de metadatos temporales. */
    val FechaDeOperacion = "Fecha de la actividad"
    val RegistradoEnDispositivo = "Registrado en dispositivo"
    /** Acción de borrado del importe (accesible). */
    val BorrarImporte = "Borrar importe"
    // ------------------------------------------------------------------
    // Patrones de apps de consumo: historial en tarjetas, favoritos en
    // carrusel, pestañas cápsula con conteo y dock de acciones del
    // detalle QR.
    // ------------------------------------------------------------------
    /** Pestañas del historial (con conteo real). */
    val Todas = "Todas"
    val ComprobantesSueltos = "Comprobantes sueltos"
    val RespaldoSeguro = "Respaldo seguro"
    val RegistrosLocales = "registros locales"
    /** Prefijo de la hora de registro local (metadato temporal). */
    val RegPrefijo = "Reg: "
    val TodosLosDestinos = "Todos los destinos"
    /** Encabezado de la lista cuando el carrusel ya muestra los favoritos. */
    val OtrosDestinos = "Otros destinos"
    /** Sufijo de conteo para el badge del header editorial de Contextos. */
    val Grupos = "grupos"
    /** Etiqueta de la tarjeta resumen del mes en la lista de operaciones. */
    val ResumenDelMes = "Resumen del mes"
    /** Título de la sección de selección de ícono en el diálogo de creación de contexto. */
    val Icono = "Ícono"
    /** Estado vacío propio del filtro Favoritos cuando no hay ninguno. */
    val AunNoHayFavoritos = "Aún no tienes favoritos"
    val MarcaUnDestinoConEstrella = "Marca un destino con la estrella para verlo aquí."
    /** Acción que sale del filtro Favoritos vacío hacia la lista completa. */
    val VerTodos = "Ver todos"
    val VerQr = "Ver QR"
    val AnadirDestino = "Añadir destino"
    val AlmacenamientoLocal = "Almacenamiento 100% local"
    val DatosNuncaSalen = "Tus datos nunca salen de tu teléfono"
    val IndexacionSinInternet = "Indexación y análisis instantáneo sin internet."
    /** Detalle QR: guía de uso, acción de exhibición y dock. */
    val MuestraEsteCodigo = "Muéstralo para cobrar o compártelo para pagar."
    val PantallaCompleta = "Pantalla completa"
    val Copiar = "Copiar"
    val Copiado = "Copiado"
    /** Contenido del QR en el Detalle: plegado del bloque
     * (reutiliza VerMas de S09). */
    val VerMenos = "Ver menos"
    val FechaDeAlta = "Fecha de alta"
    val EditarMetadatosReemplazarQr = "Editar metadatos / reemplazar QR"
    val IntegridadHistorica = "Editar este destino no cambia tus actividades guardadas."
    // ------------------------------------------------------------------
    // Acceso local (sin cuenta): configuración de PIN, desbloqueo y
    // bloqueo. El PIN protege el acceso en el dispositivo; NO es la
    // contraseña del sistema ni una credencial remota.
    // ------------------------------------------------------------------
    val ConfiguraTuPin = "Configura tu PIN"
    val ConfiguraTuPinDescripcion = "Protege el acceso aquí; no es el PIN del teléfono."
    /** Etiqueta del campo de PIN nuevo al crear el código (onboarding). */
    val LabelNuevoPin = "Nuevo PIN"
    /** Etiqueta del campo de confirmación de PIN al crear el código. */
    val LabelConfirmarPin = "Confirma el PIN"
    /** Etiqueta del campo de PIN al desbloquear. */
    val LabelPin = "PIN"
    /** Estado vacío cuando aún no hay PIN configurado. */
    val SinPinConfigurado = "Aún no tienes PIN configurado"
    /** Acción del paso "crear el código" del onboarding (S00, V1.16). */
    val Continuar = "Continuar"
    val ConfirmaElPin = "Confirma el PIN"
    val GuardarPin = "Guardar PIN"
    val DesbloqueaAgendaQr = "Desbloquea Agenda QR"
    val DesbloqueaAgendaQrDescripcion = "Introduce tu PIN para continuar."
    val Desbloquear = "Desbloquear"
    val Bloquear = "Bloquear"
    val PinErrorCorto = "El PIN debe tener al menos 4 dígitos"
    val PinErrorLargo = "El PIN no puede tener más de 12 dígitos"
    val PinErrorSoloDigitos = "El PIN solo puede contener dígitos"
    val PinErrorNoCoinciden = "Los PIN no coinciden"
    val PinErrorIncorrecto = "PIN incorrecto"
    val PinErrorBloqueado = "Demasiados intentos. Espera antes de reintentar."
    val IntentosRestantes = "Intentos restantes: "
    /** Tecla de borrado del teclado del PIN (S00): nombre accesible. */
    val BorrarDigito = "Borrar dígito"
    val CuentaYRespaldo = "Cuenta y respaldo"
    val CuentaConectada = "Cuenta conectada"
    val ConectarCuentaDescripcion = "Opcional: respalda y sincroniza tus datos."
    val DesconectarCuenta = "Desconectar cuenta"
    val DatosLocalesSeConservan = "Al desconectar, tus datos locales se conservan aquí."
    // ------------------------------------------------------------------
    // Biometría (atajo de desbloqueo; el PIN sigue siendo obligatorio
    // como alternativa y la biometría nunca cifra datos).
    // ------------------------------------------------------------------
    val UsarBiometria = "Usar biometría"
    val BiometriaNoDisponible = "La biometría no está disponible aquí; usa tu PIN."
    // ------------------------------------------------------------------
    // Modo de demostración (datos ficticios aislados, sin cuenta ni red).
    // ------------------------------------------------------------------
    val ExplorarDemostracion = "Explorar demostración"
    val ExplorarDemostracionDescripcion = "Prueba la app con datos ficticios. No toca tu información."
    val ModoDemostracion = "Modo demostración · datos ficticios"
    val SalirDeDemostracion = "Salir de demostración"
    val DemostracionAislada = "Datos ficticios: nada se sincroniza con tu información."

    // Errores recuperables (UserFacingError). Sentence case.
    val ErrorReintentar = "Reintentar"
    val ErrorElegirOtraImagen = "Elegir otra imagen"
    val ErrorCerrar = "Cerrar"

    val ErrorSaveQrWhat = "No pudimos guardar el QR."
    val ErrorSaveQrData = "Tus cambios siguen en la pantalla."
    val ErrorDeleteQrWhat = "No pudimos eliminar el QR."
    val ErrorDeleteQrData = "El QR sigue guardado."
    val ErrorSaveOperationWhat = "No pudimos guardar la actividad."
    val ErrorSaveOperationData = "Tus cambios siguen en la pantalla."
    val ErrorDeleteOperationWhat = "No pudimos eliminar la actividad."
    val ErrorDeleteOperationData = "La operación sigue guardada."
    val ErrorSaveReceiptWhat = "No pudimos guardar el comprobante."
    val ErrorSaveReceiptData = "El comprobante no se guardó."
    val ErrorDeleteReceiptWhat = "No pudimos eliminar el comprobante."
    val ErrorDeleteReceiptData = "El comprobante sigue guardado."
    val ErrorComprobanteOpenWhat = "No pudimos abrir el comprobante."
    val ErrorComprobanteOpenData = "El comprobante sigue guardado."
    val ErrorSearchNetworkWhat = "No pudimos buscar. Revisa tu conexión."
    val ErrorSearchWhat = "No pudimos buscar."
    val ErrorSearchData = "Tu información está a salvo."
    val ErrorSignInNetworkWhat = "No pudimos conectarnos. Revisa tu conexión."
    val ErrorSignInWhat = "Correo o contraseña incorrectos."
    val ErrorSignInData = "Tus credenciales no se guardaron."
    val ErrorSignUpNetworkWhat = "No pudimos conectarnos. Revisa tu conexión."
    val ErrorSignUpWhat = "No pudimos crear la cuenta."
    val ErrorSignUpData = "No se creó ninguna cuenta."
    val ErrorSignOutWhat = "No pudimos cerrar sesión."
    val ErrorSignOutData = "Tu información está guardada en el dispositivo."
    val ErrorImportReadWhat = "No se pudo abrir el archivo compartido."
    val ErrorImportReadData = "Nada se guardó."
    val ErrorImportBatchSaveWhat = "No pudimos guardar la importación."
    val ErrorImportBatchSaveData = "Los elementos reconocidos siguen pendientes de guardar."
    val ErrorContextSaveWhat = "No pudimos crear el contexto."
    val ErrorContextSaveData = "No se guardó nada."
    val ErrorContextOpenWhat = "No encontramos este contexto."
    val ErrorContextOpenData = "Tus demás datos están bien."
    val ErrorCameraPermissionWhat = "No pudimos abrir la cámara."
    val ErrorCameraPermissionData = "Concede el permiso o usa Galería."
    val ErrorDuplicateReceiptWhat = "Ya existe un comprobante igual."
    val ErrorDuplicateReceiptData = "No se creó ninguna copia."
    val ErrorComprobanteNotFoundWhat = "No encontramos este comprobante."
    val ErrorComprobanteNotFoundData = "Pudo haber sido eliminado."
    val ErrorOperationNotFoundWhat = "No encontramos esta actividad."
    val ErrorOperationNotFoundData = "Pudo haber sido eliminada."
}
