package com.esteticash.service;

import com.esteticash.dto.*;
import com.esteticash.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final RegistroEntradaRepository entradaRepo;
    private final RegistroSaidaRepository saidaRepo;
    private final RegistroTransferenciaRepository transfRepo;

    public DashboardResumoDTO resumo(Long uid, LocalDate ini, LocalDate fim) {
        BigDecimal entradas   = entradaRepo.somarPorPeriodo(uid, ini, fim);
        BigDecimal saidas     = saidaRepo.somarPorPeriodo(uid, ini, fim);
        BigDecimal retiradas  = transfRepo.somarPorPeriodo(uid, ini, fim);
        BigDecimal lucro      = entradas.subtract(saidas).subtract(retiradas);
        BigDecimal nfeEmit    = entradaRepo.somarNfeEmitida(uid, ini, fim);
        BigDecimal nfePend    = entradaRepo.somarNfePendente(uid, ini, fim);
        BigDecimal totalPF    = entradaRepo.somarPF(uid, ini, fim);
        BigDecimal totalPJ    = entradaRepo.somarPJ(uid, ini, fim);
        BigDecimal taxas      = entradaRepo.somarTaxasCartao(uid, ini, fim);

        return new DashboardResumoDTO(entradas, saidas, lucro,
                nfeEmit, nfePend, totalPF, totalPJ, taxas, retiradas);
    }

    public List<GraficoItemDTO> grafico(Long uid, LocalDate ini, LocalDate fim) {
        List<Object[]> ent  = entradaRepo.graficoEntradas(uid, ini, fim);
        List<Object[]> sai  = saidaRepo.graficoSaidas(uid, ini, fim);

        // chave: "ano-mes"
        Map<String, BigDecimal> mapEnt = new LinkedHashMap<>();
        Map<String, BigDecimal> mapSai = new LinkedHashMap<>();

        String[] MESES = {"Jan","Fev","Mar","Abr","Mai","Jun",
                          "Jul","Ago","Set","Out","Nov","Dez"};

        for (Object[] r : ent) {
            int mes = ((Number)r[0]).intValue();
            int ano = ((Number)r[1]).intValue();
            mapEnt.put(ano+"-"+mes, (BigDecimal)r[2]);
        }
        for (Object[] r : sai) {
            int mes = ((Number)r[0]).intValue();
            int ano = ((Number)r[1]).intValue();
            mapSai.put(ano+"-"+mes, (BigDecimal)r[2]);
        }

        Set<String> chaves = new LinkedHashSet<>();
        chaves.addAll(mapEnt.keySet());
        chaves.addAll(mapSai.keySet());

        List<GraficoItemDTO> resultado = new ArrayList<>();
        for (String chave : chaves) {
            String[] partes = chave.split("-");
            int mes = Integer.parseInt(partes[1]);
            int ano = Integer.parseInt(partes[0]);
            String label = MESES[mes-1] + "/" + String.valueOf(ano).substring(2);
            resultado.add(new GraficoItemDTO(
                label,
                mapEnt.getOrDefault(chave, BigDecimal.ZERO),
                mapSai.getOrDefault(chave, BigDecimal.ZERO)
            ));
        }
        return resultado;
    }
}
