package br.com.lp2.trabalho.repository;

import br.com.lp2.trabalho.model.Chamado;
import br.com.lp2.trabalho.model.enums.StatusChamado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Integer> {

    List<Chamado> findByStatus(StatusChamado status);

    List<Chamado> findBySolicitanteMatricula(String matricula);

    List<Chamado> findBySolicitanteMatriculaAndStatus(String matricula, StatusChamado status);

    List<Chamado> findByTecnicoMatricula(String matricula);

}
