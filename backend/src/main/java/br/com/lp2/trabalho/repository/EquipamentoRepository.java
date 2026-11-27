package br.com.lp2.trabalho.repository;

import br.com.lp2.trabalho.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipamentoRepository extends JpaRepository<Equipamento, String> {

}
