package at.etwodigital.core.mapper;

import java.util.List;

public interface BaseMapper<E,D> {
    D toDto(E row);
    E toEntity(D dto);
    default List<D> toDtos(List<E> rows) {
        return rows.stream().map(this::toDto).toList();
    }
}
