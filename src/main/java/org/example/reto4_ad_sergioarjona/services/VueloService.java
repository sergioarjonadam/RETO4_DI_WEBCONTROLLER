package org.example.reto4_ad_sergioarjona.services;

import org.bson.types.ObjectId;
import org.example.reto4_ad_sergioarjona.entities.Vuelo;
import org.example.reto4_ad_sergioarjona.exceptions.InvalidRequestException;
import org.example.reto4_ad_sergioarjona.exceptions.VueloNotFoundException;
import org.example.reto4_ad_sergioarjona.repositories.VueloRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Servicio de operaciones sobre vuelos.
 */
@Service
public class VueloService {

    private static final List<String> AEROLINEAS_DEFAULT = List.of(
            "Iberia", "Emirates", "Delta Airlines", "Air France", "British Airways",
            "Lufthansa", "Ryanair", "Vueling", "KLM", "Turkish Airlines");

    private static final Map<String, String> CODIGO_AEROLINEA = new HashMap<>();
    static {
        CODIGO_AEROLINEA.put("iberia", "IB");
        CODIGO_AEROLINEA.put("emirates", "EK");
        CODIGO_AEROLINEA.put("delta airlines", "DL");
        CODIGO_AEROLINEA.put("air france", "AF");
        CODIGO_AEROLINEA.put("british airways", "BA");
        CODIGO_AEROLINEA.put("lufthansa", "LH");
        CODIGO_AEROLINEA.put("ryanair", "FR");
        CODIGO_AEROLINEA.put("vueling", "VY");
        CODIGO_AEROLINEA.put("klm", "KL");
        CODIGO_AEROLINEA.put("turkish airlines", "TK");
    }

    private final VueloRepository vueloRepository;

    public VueloService(VueloRepository vueloRepository) {
        this.vueloRepository = vueloRepository;
    }

    /**
     * Devuelve todos los vuelos.
     *
     * @return lista de vuelos.
     */
    public List<Vuelo> findAll() {
        return vueloRepository.findAll();
    }

    /**
     * Busca un vuelo por id.
     *
     * @param id identificador del vuelo.
     * @return vuelo encontrado.
     */
    public Vuelo findById(String id) {
        if (!ObjectId.isValid(id)) {
            throw new InvalidRequestException("El id del vuelo no tiene formato ObjectId valido");
        }

        return vueloRepository
                .findById(new ObjectId(id))
                .orElseThrow(() -> new VueloNotFoundException("No existe vuelo con id: " + id));
    }

    /**
     * Crea o actualiza un vuelo con validaciones completas.
     *
     * @param vuelo vuelo a guardar.
     * @return vuelo creado/actualizado.
     */
    public Vuelo save(Vuelo vuelo) {
        validateVuelo(vuelo);
        return vueloRepository.save(vuelo);
    }

    /**
     * Valida todos los campos obligatorios de un vuelo.
     *
     * @param vuelo vuelo a validar.
     */
    private void validateVuelo(Vuelo vuelo) {
        if (vuelo == null) {
            throw new InvalidRequestException("El cuerpo de vuelo no puede ser nulo");
        }
        if (vuelo.getCodigoVuelo() == null || vuelo.getCodigoVuelo().isBlank()) {
            throw new InvalidRequestException("El codigo de vuelo es obligatorio");
        }
        if (vuelo.getAerolinea() == null || vuelo.getAerolinea().isBlank()) {
            throw new InvalidRequestException("La aerolinea es obligatoria");
        }
        if (vuelo.getOrigenId() == null || vuelo.getOrigenId().isBlank()) {
            throw new InvalidRequestException("El aeropuerto de origen es obligatorio");
        }
        if (vuelo.getDestinoId() == null || vuelo.getDestinoId().isBlank()) {
            throw new InvalidRequestException("El aeropuerto de destino es obligatorio");
        }
        if (vuelo.getOrigenId().equals(vuelo.getDestinoId())) {
            throw new InvalidRequestException("El origen y destino no pueden ser iguales");
        }
        if (vuelo.getFechaSalida() == null) {
            throw new InvalidRequestException("La fecha de salida es obligatoria");
        }
        if (vuelo.getFechaLlegada() == null) {
            throw new InvalidRequestException("La fecha de llegada es obligatoria");
        }
        if (vuelo.getFechaLlegada().isBefore(vuelo.getFechaSalida()) || 
            vuelo.getFechaLlegada().isEqual(vuelo.getFechaSalida())) {
            throw new InvalidRequestException("La fecha de llegada debe ser posterior a la de salida");
        }
        if (vuelo.getPrecio() == null || vuelo.getPrecio() <= 0) {
            throw new InvalidRequestException("El precio debe ser mayor que cero");
        }
        if (vuelo.getAsientosDisponibles() == null || vuelo.getAsientosDisponibles() < 0) {
            throw new InvalidRequestException("Los asientos disponibles no pueden ser negativos");
        }
        if (vuelo.getEstado() == null || vuelo.getEstado().isBlank()) {
            throw new InvalidRequestException("El estado del vuelo es obligatorio");
        }
    }

    /**
     * Busca un vuelo por codigo.
     *
     * @param codigoVuelo codigo del vuelo.
     * @return vuelo encontrado.
     */
    public Vuelo findByCodigoVuelo(String codigoVuelo) {
        return vueloRepository
                .findByCodigoVuelo(codigoVuelo)
                .orElseThrow(() -> new VueloNotFoundException("No existe vuelo con codigo: " + codigoVuelo));
    }

    /**
     * Busca vuelos con filtros opcionales.
     *
     * @param origen codigo de aeropuerto origen (opcional).
     * @param destino codigo de aeropuerto destino (opcional).
     * @param fecha fecha de salida (opcional).
     * @return lista de vuelos filtrados.
     */
    public List<Vuelo> buscarConFiltros(String origen, String destino, LocalDate fecha) {
        boolean tieneOrigen = origen != null && !origen.isBlank();
        boolean tieneDestino = destino != null && !destino.isBlank();
        boolean tieneFecha = fecha != null;

        if (tieneOrigen && tieneDestino && tieneFecha) {
            LocalDateTime inicio = fecha.atStartOfDay();
            LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
            return vueloRepository.findByOrigenDestinoAndFecha(origen, destino, inicio, fin);
        }

        if (tieneOrigen && tieneDestino) {
            return vueloRepository.findByOrigenIdAndDestinoId(origen, destino);
        }

        if (tieneOrigen) {
            return vueloRepository.findByOrigenId(origen);
        }

        if (tieneDestino) {
            return vueloRepository.findByDestinoId(destino);
        }

        if (tieneFecha) {
            LocalDateTime inicio = fecha.atStartOfDay();
            LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
            return vueloRepository.findByFechaSalidaBetween(inicio, fin);
        }

        return vueloRepository.findAll();
    }

    /**
     * Busca vuelos con filtros avanzados y ordenacion.
     *
     * @param origen codigo de aeropuerto origen (opcional).
     * @param destino codigo de aeropuerto destino (opcional).
     * @param fecha fecha de salida (opcional).
     * @param aerolinea nombre de aerolinea (opcional).
     * @param precioMin precio minimo (opcional).
     * @param precioMax precio maximo (opcional).
     * @param ordenarPor campo para ordenar: "precio", "fecha", "aerolinea" (opcional).
     * @param direccion direccion de ordenacion: "asc" o "desc" (opcional).
     * @return lista de vuelos filtrados y ordenados.
     */
    public List<Vuelo> buscarConFiltrosAvanzados(String origen, String destino, LocalDate fecha,
                                                  String aerolinea, Double precioMin, Double precioMax,
                                                  String ordenarPor, String direccion) {
        List<Vuelo> vuelos = buscarConFiltros(origen, destino, fecha);

        boolean tieneAerolinea = aerolinea != null && !aerolinea.isBlank();
        boolean tienePrecioMin = precioMin != null && precioMin > 0;
        boolean tienePrecioMax = precioMax != null && precioMax > 0;

        if (tieneAerolinea || tienePrecioMin || tienePrecioMax) {
            vuelos = vuelos.stream()
                    .filter(v -> !tieneAerolinea || aerolinea.equalsIgnoreCase(v.getAerolinea()))
                    .filter(v -> !tienePrecioMin || (v.getPrecio() != null && v.getPrecio() >= precioMin))
                    .filter(v -> !tienePrecioMax || (v.getPrecio() != null && v.getPrecio() <= precioMax))
                    .collect(Collectors.toList());
        }

        if (ordenarPor != null && !ordenarPor.isBlank()) {
            boolean asc = direccion == null || "asc".equalsIgnoreCase(direccion);
            Comparator<Vuelo> comparator = getComparator(ordenarPor);
            if (comparator != null) {
                if (!asc) {
                    comparator = comparator.reversed();
                }
                vuelos = vuelos.stream().sorted(comparator).collect(Collectors.toList());
            }
        }

        return vuelos;
    }

    /**
     * Obtiene el comparador segun el campo de ordenacion.
     */
    private Comparator<Vuelo> getComparator(String campo) {
        return switch (campo.toLowerCase()) {
            case "precio" -> Comparator.comparing(Vuelo::getPrecio, Comparator.nullsLast(Double::compareTo));
            case "fecha" -> Comparator.comparing(Vuelo::getFechaSalida, Comparator.nullsLast(LocalDateTime::compareTo));
            case "aerolinea" -> Comparator.comparing(Vuelo::getAerolinea, Comparator.nullsLast(String::compareToIgnoreCase));
            default -> null;
        };
    }

    /**
     * Devuelve la lista de aerolineas distintas.
     *
     * @return lista de nombres de aerolineas.
     */
    public List<String> getAerolineasDisponibles() {
        return vueloRepository.findAll().stream()
                .map(Vuelo::getAerolinea)
                .filter(a -> a != null && !a.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Devuelve la lista de aerolineas para el formulario de vuelo.
     * Combina las aerolineas de la BD con las predefinidas.
     */
    public List<String> getAerolineasParaFormulario() {
        Set<String> todas = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        todas.addAll(AEROLINEAS_DEFAULT);
        todas.addAll(getAerolineasDisponibles());
        return new ArrayList<>(todas);
    }

    /**
     * Obtiene el codigo IATA de una aerolinea (2 letras).
     */
    public String getCodigoAerolinea(String aerolinea) {
        if (aerolinea == null || aerolinea.isBlank()) {
            return "XX";
        }
        String key = aerolinea.trim().toLowerCase();
        String codigo = CODIGO_AEROLINEA.get(key);
        if (codigo != null) {
            return codigo;
        }
        return aerolinea.length() >= 2
                ? aerolinea.substring(0, 2).toUpperCase()
                : aerolinea.toUpperCase();
    }

    /**
     * Genera un codigo de vuelo unico: prefijo de aerolinea + 4 digitos.
     */
    public String generarCodigoVuelo(String aerolinea) {
        String prefijo = getCodigoAerolinea(aerolinea);

        List<Vuelo> vuelosConPrefijo = vueloRepository.findAll().stream()
                .filter(v -> v.getCodigoVuelo() != null && v.getCodigoVuelo().toUpperCase().startsWith(prefijo))
                .toList();

        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefijo) + "(\\d{4})$", Pattern.CASE_INSENSITIVE);
        int maxNum = 0;
        for (Vuelo v : vuelosConPrefijo) {
            Matcher m = pattern.matcher(v.getCodigoVuelo());
            if (m.matches()) {
                int num = Integer.parseInt(m.group(1));
                if (num > maxNum) maxNum = num;
            }
        }
        int siguiente = maxNum + 1;
        return prefijo + String.format("%04d", siguiente);
    }

    /**
     * Elimina un vuelo por id.
     *
     * @param id identificador del vuelo.
     */
    public void deleteById(String id) {
        if (!ObjectId.isValid(id)) {
            throw new InvalidRequestException("El id del vuelo no tiene formato ObjectId valido");
        }
        vueloRepository.deleteById(new ObjectId(id));
    }

    /**
     * Cuenta el total de vuelos.
     *
     * @return numero total de vuelos.
     */
    public long count() {
        return vueloRepository.count();
    }
}
