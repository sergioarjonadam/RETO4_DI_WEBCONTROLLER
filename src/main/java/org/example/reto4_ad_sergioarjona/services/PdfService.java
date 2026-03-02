package org.example.reto4_ad_sergioarjona.services;

import com.lowagie.text.DocumentException;
import org.example.reto4_ad_sergioarjona.entities.Aeropuerto;
import org.example.reto4_ad_sergioarjona.entities.Reserva;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/**
 * Servicio para generacion de PDFs.
 */
@Service
public class PdfService {

    private final TemplateEngine templateEngine;
    private final AeropuertoService aeropuertoService;

    public PdfService(TemplateEngine templateEngine, AeropuertoService aeropuertoService) {
        this.templateEngine = templateEngine;
        this.aeropuertoService = aeropuertoService;
    }

    /**
     * Genera un PDF con los datos de una reserva.
     *
     * @param reserva reserva a incluir en el PDF.
     * @return bytes del PDF generado.
     */
    public byte[] generarPdfReserva(Reserva reserva) throws DocumentException {
        Context context = new Context();
        context.setVariable("reserva", reserva);

        Aeropuerto origen = aeropuertoService.findById(reserva.getOrigenId());
        Aeropuerto destino = aeropuertoService.findById(reserva.getDestinoId());

        context.setVariable("origen", origen);
        context.setVariable("destino", destino);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        if (reserva.getFechaReserva() != null) {
            context.setVariable("fechaReservaFormateada", reserva.getFechaReserva().format(dateFormatter));
        }
        if (reserva.getFechaVuelo() != null) {
            context.setVariable("fechaVueloFormateada", reserva.getFechaVuelo().format(dateFormatter));
        }

        String html = templateEngine.process("pdf/reserva-pdf", context);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(html);
            renderer.layout();
            renderer.createPDF(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF: " + e.getMessage(), e);
        }
    }
}
