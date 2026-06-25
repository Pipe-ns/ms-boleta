package com.pub.boleta.repository;

import com.pub.boleta.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    Optional<Boleta> findByIdPedido(Long idPedido);
    List<Boleta> findByIdCliente(Long idCliente);
    List<Boleta> findByEstado(String estado);

    List<Boleta> findByFechaEmisionBetween(LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT COALESCE(SUM(b.total), 0) FROM Boleta b " +
           "WHERE b.fechaEmision BETWEEN :inicio AND :fin AND b.estado = 'PAGADA'")
    BigDecimal sumTotalByFechaEmisionBetween(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(b) FROM Boleta b " +
           "WHERE b.fechaEmision BETWEEN :inicio AND :fin AND b.estado = 'PAGADA'")
    Long countByFechaEmisionBetween(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}
