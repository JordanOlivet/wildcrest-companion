package io.lakio.wildcrest.companion.languagemix;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/** Resource packs held in memory, the lowest first, answering as the game's resource manager does for one file. */
public final class FakeResources implements ResourceManager {

    private final Map<String, Map<ResourceLocation, String>> packs = new LinkedHashMap<>();

    /** Adds a file to a pack; a pack named for the first time goes above the packs already there. */
    public FakeResources file(String pack, String location, String content) {
        packs.computeIfAbsent(pack, id -> new LinkedHashMap<>()).put(ResourceLocation.parse(location), content);
        return this;
    }

    @Override
    public Set<String> getNamespaces() {
        Set<String> namespaces = new TreeSet<>();
        packs.values().forEach(files -> files.keySet().forEach(location -> namespaces.add(location.getNamespace())));
        return namespaces;
    }

    @Override
    public List<Resource> getResourceStack(ResourceLocation location) {
        List<Resource> stack = new ArrayList<>();
        packs.forEach((pack, files) -> {
            String content = files.get(location);
            if (content != null) {
                stack.add(new Resource(new Pack(pack), () -> new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))));
            }
        });
        return stack;
    }

    @Override
    public Optional<Resource> getResource(ResourceLocation location) {
        List<Resource> stack = getResourceStack(location);
        return stack.isEmpty() ? Optional.empty() : Optional.of(stack.get(stack.size() - 1));
    }

    @Override
    public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map<ResourceLocation, List<Resource>> listResourceStacks(String path, Predicate<ResourceLocation> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<PackResources> listPacks() {
        throw new UnsupportedOperationException();
    }

    /** A pack that only has a name: the mix asks a resource for nothing else. */
    private record Pack(String id) implements PackResources {

        @Override
        public PackLocationInfo location() {
            return new PackLocationInfo(id, Component.literal(id), PackSource.BUILT_IN, Optional.empty());
        }

        @Override
        public IoSupplier<InputStream> getRootResource(String... path) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void close() {
        }
    }
}
