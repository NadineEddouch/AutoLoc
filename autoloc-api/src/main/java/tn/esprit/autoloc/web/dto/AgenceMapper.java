package tn.esprit.autoloc.web.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import java.util.List;

@Mapper(componentModel = "spring")
public interface AgenceMapper {
    AgenceDTO toDto(Agence agence);
    Agence toEntity(AgenceDTO agenceDTO);

    // Atelier 12-13 - Question 9 : Mapping de la projection avec nombre d'employés
    @Mapping(source = "nbEmployes", target = "nbEmployes")
    AgenceDTO toDto(AgenceEmployeCountDTO agenceEmployeCountDTO);

    @Mapping(source = "nbEmployes", target = "nbEmployes")
    List<AgenceDTO> toDtoListFromProjection(List<AgenceEmployeCountDTO> agenceEmployeCountDTOs);

    List<AgenceDTO> toDtoList(List<Agence> agences);
    List<Agence> toEntityList(List<AgenceDTO> agenceDTOs);
}
