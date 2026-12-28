package com.juanfedevmaster.app.pideya.administracion.dto;

import com.juanfedevmaster.app.pideya.acceso.dto.CuentaDto;
import java.util.List;

public record UsuariosResponse(List<CuentaDto> usuarios, int pagina, int totalPaginas) {
}
