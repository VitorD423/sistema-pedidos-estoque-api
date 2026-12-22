package br.com.vitordiego.pedidos.categoria;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public Categoria cadastrar(String nome) {
        Categoria categoria = new Categoria(nome);
        return repository.save(categoria);
    }

    public List<Categoria> listar() {
        return repository.findAll();
    }
}