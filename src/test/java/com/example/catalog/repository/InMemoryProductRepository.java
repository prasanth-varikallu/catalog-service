package com.example.catalog.repository;

import com.example.catalog.model.Product;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> store = new ConcurrentHashMap<>();

    public void clear() { store.clear(); }
    public void put(Product p) { store.put(p.id(), p); }

    @Override
    public <S extends Product> Mono<S> save(S entity) {
        String id = entity.id() == null ? UUID.randomUUID().toString() : entity.id();
        Product saved = new Product(id, entity.sku(), entity.name(), entity.description(),
                entity.price(), entity.currency(), entity.tags(), entity.active(),
                entity.createdAt() == null ? Instant.now() : entity.createdAt());
        store.put(id, saved);
        return Mono.just((S) saved);
    }

    @Override
    public <S extends Product> Flux<S> saveAll(Iterable<S> entities) {
        return Flux.fromIterable(entities).flatMap(this::save);
    }

    @Override
    public <S extends Product> Flux<S> saveAll(Publisher<S> entityStream) {
        return Flux.from(entityStream).flatMap(this::save);
    }

    @Override
    public Mono<Product> findById(String s) { return Mono.justOrEmpty(store.get(s)); }

    @Override
    public Mono<Product> findById(Publisher<String> idPublisher) {
        return Mono.from(idPublisher).flatMap(this::findById);
    }

    @Override
    public Mono<Boolean> existsById(String s) { return Mono.just(store.containsKey(s)); }

    @Override
    public Mono<Boolean> existsById(Publisher<String> idPublisher) {
        return Mono.from(idPublisher).map(store::containsKey);
    }

    @Override
    public Flux<Product> findAll() { return Flux.fromIterable(store.values()); }

    @Override
    public Flux<Product> findAllById(Iterable<String> strings) {
        List<Product> list = new ArrayList<>();
        for (String id : strings) {
            Product p = store.get(id);
            if (p != null) list.add(p);
        }
        return Flux.fromIterable(list);
    }

    @Override
    public Flux<Product> findAllById(Publisher<String> idStream) {
        return Flux.from(idStream).flatMap(id -> findById(id));
    }

    @Override
    public Mono<Long> count() { return Mono.just((long) store.size()); }

    @Override
    public Mono<Void> deleteById(String s) { store.remove(s); return Mono.empty(); }

    @Override
    public Mono<Void> deleteById(Publisher<String> idPublisher) {
        return Mono.from(idPublisher).doOnNext(store::remove).then();
    }

    @Override
    public Mono<Void> delete(Product entity) { store.remove(entity.id()); return Mono.empty(); }

    @Override
    public Mono<Void> deleteAllById(Iterable<? extends String> strings) {
        for (String id : strings) store.remove(id);
        return Mono.empty();
    }

    @Override
    public Mono<Void> deleteAll(Iterable<? extends Product> entities) {
        for (Product p : entities) store.remove(p.id());
        return Mono.empty();
    }

    @Override
    public Mono<Void> deleteAll(Publisher<? extends Product> entityStream) {
        return Flux.from(entityStream).doOnNext(p -> store.remove(p.id())).then();
    }

    @Override
    public Mono<Void> deleteAll() { store.clear(); return Mono.empty(); }

    @Override
    public Mono<Product> findBySku(String sku) {
        return Mono.justOrEmpty(store.values().stream().filter(p -> sku.equals(p.sku())).findFirst());
    }

    @Override
    public Flux<Product> findByActive(boolean active) {
        return Flux.fromIterable(store.values().stream().filter(p -> p.active() == active).toList());
    }
}
