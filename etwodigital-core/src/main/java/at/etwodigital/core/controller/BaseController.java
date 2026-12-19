package at.etwodigital.core.controller;

import at.etwodigital.core.entity.BaseEntity;
import at.etwodigital.core.service.BaseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.*;

public abstract class BaseController<E extends BaseEntity,D> {
    private final BaseService<E,D> service;
    protected BaseController(BaseService<E,D> service) { this.service = service; }

    @GetMapping public List<D> all() { return service.all(); }

    @PostMapping @Transactional(isolation=Isolation.SERIALIZABLE)
    public D create(@Valid @RequestBody D dto) { return service.save(null, dto); }

    @PutMapping("/{id}") @Transactional(isolation=Isolation.SERIALIZABLE)
    public D edit(@PathVariable Long id, @Valid @RequestBody D dto) { return service.save(id, dto); }

    @DeleteMapping("/{id}") @Transactional
    public void delete(@PathVariable Long id) { service.repo().deleteById(id); }
}
