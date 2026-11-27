package br.com.eyesproject.eyes_project_back.modules.scan.presentation.controllers;

import br.com.eyesproject.eyes_project_back.global.exceptions.ConflictException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scan-history")
@RequiredArgsConstructor
public class ScanHistoryController {
    private final JdbcClient jdbc;

    @GetMapping
    public List<Entry> list() {
        return jdbc.sql("""
                SELECT id, scan_date AS date, camera, duration, frames, alerts, summary, source
                FROM tb_scan_history ORDER BY scan_date DESC, created_at DESC, id
                """).query(Entry.class).list();
    }

    @PostMapping(consumes = "application/json")
    @Transactional
    public Entry save(@Valid @RequestBody CreateEntry request) {
        String summary = request.summary() == null ? "" : request.summary().trim();
        String source = "Simulação".equals(request.source()) ? "Simulação" : "Registro manual";
        Entry entry = new Entry(request.id(), request.date(), request.camera(), request.duration(),
                request.frames(), request.alerts(), summary, source);
        jdbc.sql("""
                INSERT INTO tb_scan_history (id, scan_date, camera, duration, frames, alerts, summary, source)
                VALUES (:id, :date, :camera, :duration, :frames, :alerts, :summary, :source)
                ON CONFLICT (id) DO NOTHING
                """).paramSource(entry).update();
        Entry saved = jdbc.sql("""
                SELECT id, scan_date AS date, camera, duration, frames, alerts, summary, source
                FROM tb_scan_history WHERE id = :id
                """).param("id", entry.id()).query(Entry.class).single();
        if (!saved.equals(entry)) {
            throw new ConflictException("Este identificador já pertence a outro registro.");
        }
        return saved;
    }

    public record CreateEntry(
            @NotNull UUID id,
            @NotNull LocalDate date,
            @NotNull @Pattern(regexp = "Interna|USB") String camera,
            @Pattern(regexp = "(?:[0-9]{1,4}(?:\\.[0-9]+)?) min") @Size(max = 30) String duration,
            @Min(0) @Max(1_000_000) Integer frames,
            @Min(0) @Max(1_000_000) Integer alerts,
            @Size(max = 240) String summary,
            @Pattern(regexp = "Simulação|Registro manual") String source) {}

    public record Entry(UUID id, LocalDate date, String camera, String duration, Integer frames,
                        Integer alerts, String summary, String source) {}
}
