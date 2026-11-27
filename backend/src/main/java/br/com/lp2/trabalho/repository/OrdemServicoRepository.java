package br.com.lp2.trabalho.repository;

import br.com.lp2.trabalho.model.OrdemServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Integer> {

    boolean existsByChamadoId(Integer chamadoId);

}
