package dev.ia.travel;

import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class BookingTools {

    @Inject
    BookingService bookingService;

    @Tool(name = "getBookingDetails",
            description = "Obtém os detalhes completos de uma reserva com base em seu número de identificação (bookingId).")
    public String getBookingDetails(
            @ToolArg(description = "O ID numérico único da reserva (ex: 12345)") String bookingId) {
        Long id = parseBookingId(bookingId);
        if (id == null) {
            return "ID de reserva inválido: " + bookingId;
        }
        return bookingService.getBookingDetails(id)
                .map(Booking::toString)
                .orElse("Reserva com ID " + id + " não encontrada.");
    }

    @Tool(name = "cancelBooking",
            description = """
                Cancela uma reserva existente com base no seu ID (bookingId).
                O usuário deve estar autenticado.
            """)
    public String cancelBooking(
            @ToolArg(description = "ID numérico da reserva a cancelar (ex: 12345)") String bookingId,
            @ToolArg(description = "Usuário que está tentando cancelar a reserva") String name) {
        Long id = parseBookingId(bookingId);
        if (id == null) {
            return "ID de reserva inválido: " + bookingId;
        }
        return bookingService.cancelBooking(id, name)
                .map(b -> "A reserva " + b.id() + " de " + b.customerName() + " (" + b.destination()
                        + ") foi cancelada com sucesso. Informe ao cliente que o cancelamento foi concluído.")
                .orElse("Não foi possível cancelar a reserva. Verifique se o ID está correto e se você tem permissão.");
    }

    // Modelos leves costumam enviar o ID como texto ("67890") em vez de número.
    private Long parseBookingId(String bookingId) {
        try {
            return Long.parseLong(bookingId.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    @Tool(name = "listPackagesByCategory",
            description = "Lista os pacotes de viagem disponíveis para uma determinada categoria (ex: ADVENTURE, TREASURES).")
    public String listPackagesByCategory(
            @ToolArg(description = "Categoria utilizada como filtro para pacotes") Category category) {
        List<Booking> packages = bookingService.findPackagesByCategory(category);
        if (packages.isEmpty()) {
            return "Nenhum pacote encontrado para a categoria: " + category;
        }
        return "Pacotes encontrados para a categoria '" + category + "': " + packages.stream()
                .map(Booking::destination)
                .toList().toString();
    }
}
