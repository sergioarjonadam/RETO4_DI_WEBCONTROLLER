/**
 * Inicializa el mapa de Leaflet con la ruta del vuelo y animación.
 */
function initMapaVuelo(origenLat, origenLon, origenCiudad, origenCodigo,
                       destinoLat, destinoLon, destinoCiudad, destinoCodigo) {

    // Calcular centro del mapa
    var centerLat = (origenLat + destinoLat) / 2;
    var centerLon = (origenLon + destinoLon) / 2;

    // Crear mapa
    var map = L.map('mapa-vuelo').setView([centerLat, centerLon], 4);

    // Añadir capa de tiles
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);

    // Icono personalizado para aeropuertos
    var airportIcon = L.divIcon({
        html: '<i class="bi bi-geo-alt-fill text-primary" style="font-size: 24px;"></i>',
        iconSize: [24, 24],
        iconAnchor: [12, 24],
        popupAnchor: [0, -24],
        className: 'airport-marker'
    });

    // Marcador origen
    L.marker([origenLat, origenLon], {icon: airportIcon})
        .addTo(map)
        .bindPopup('<strong>' + origenCiudad + '</strong><br>Código: ' + origenCodigo + '<br><em>Origen</em>')
        .openPopup();

    // Marcador destino
    L.marker([destinoLat, destinoLon], {icon: airportIcon})
        .addTo(map)
        .bindPopup('<strong>' + destinoCiudad + '</strong><br>Código: ' + destinoCodigo + '<br><em>Destino</em>');

    // Línea de ruta
    var ruta = L.polyline([
        [origenLat, origenLon],
        [destinoLat, destinoLon]
    ], {
        color: '#0d6efd',
        weight: 3,
        opacity: 0.8,
        dashArray: '10, 10'
    }).addTo(map);

    // Calcular ángulo de rotación del avión
    var angle = calcularAngulo(origenLat, origenLon, destinoLat, destinoLon);

    // Icono de avión animado
    var planeIcon = L.divIcon({
        html: '<i class="bi bi-airplane-fill text-primary plane-animated" style="font-size: 24px; transform: rotate(' + angle + 'deg); display: inline-block;"></i>',
        iconSize: [24, 24],
        iconAnchor: [12, 12],
        className: 'plane-marker'
    });

    // Crear marcador del avión
    var planeMarker = L.marker([origenLat, origenLon], {icon: planeIcon}).addTo(map);

    // Ajustar vista para mostrar toda la ruta
    map.fitBounds(ruta.getBounds(), {padding: [50, 50]});

    // Iniciar animación
    animatePlane(planeMarker, origenLat, origenLon, destinoLat, destinoLon, angle);
}

/**
 * Calcula el ángulo de rotación del avión basado en la dirección del vuelo.
 */
function calcularAngulo(lat1, lon1, lat2, lon2) {
    var dLon = (lon2 - lon1) * Math.PI / 180;
    var lat1Rad = lat1 * Math.PI / 180;
    var lat2Rad = lat2 * Math.PI / 180;

    var y = Math.sin(dLon) * Math.cos(lat2Rad);
    var x = Math.cos(lat1Rad) * Math.sin(lat2Rad) - Math.sin(lat1Rad) * Math.cos(lat2Rad) * Math.cos(dLon);

    var angle = Math.atan2(y, x) * 180 / Math.PI;
    return angle + 90;
}

/**
 * Anima el avión desde origen hasta destino.
 */
function animatePlane(marker, startLat, startLon, endLat, endLon, angle) {
    var duration = 5000;
    var startTime = null;
    var animationRunning = true;

    function animate(currentTime) {
        if (!animationRunning) return;

        if (!startTime) startTime = currentTime;
        var elapsed = currentTime - startTime;
        var progress = Math.min(elapsed / duration, 1);

        // Interpolación lineal
        var currentLat = startLat + (endLat - startLat) * progress;
        var currentLon = startLon + (endLon - startLon) * progress;

        marker.setLatLng([currentLat, currentLon]);

        if (progress < 1) {
            requestAnimationFrame(animate);
        } else {
            // Reiniciar animación después de una pausa
            setTimeout(function() {
                if (animationRunning) {
                    marker.setLatLng([startLat, startLon]);
                    startTime = null;
                    requestAnimationFrame(animate);
                }
            }, 2000);
        }
    }

    requestAnimationFrame(animate);

    // Detener animación cuando el mapa se destruya o se cambie de página
    marker._map.on('unload', function() {
        animationRunning = false;
    });
}
