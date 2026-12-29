package net.auramc.mod.client.adapter;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.CompiledShader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.serialization.JsonOps;
import net.auramc.mod.AuraMc;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.ShaderProgramConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

public final class LobbyTextShader {

    private static final LobbyTextShader INSTANCE = new LobbyTextShader();
    private static final String FONT_NAMESPACE_PREFIX = "aura_";
    private static final String MARKER = "auraLobbyGui";
    private static final String NAME = "core/rendertype_text";
    private static final String VERTEX = NAME + ".vsh";
    private static final String FRAGMENT = NAME + ".fsh";
    private static final String CONFIG = NAME + ".json";

    private @Nullable CompiledShaderProgram program;
    private boolean active;

    private LobbyTextShader() {
    }

    public static LobbyTextShader get() {
        return INSTANCE;
    }

    static boolean isLobbyText(FormattedCharSequence text) {
        return !text.accept((index, style, codePoint) ->
                !style.getFont().getNamespace().startsWith(FONT_NAMESPACE_PREFIX));
    }

    public Optional<CompiledShaderProgram> activeProgram() {
        return active ? Optional.ofNullable(program) : Optional.empty();
    }

    void runWith(Runnable drawing) {
        active = true;
        try {
            drawing.run();
        } finally {
            active = false;
        }
    }

    public void reload() {
        if (program != null) {
            program.close();
            program = null;
        }
        try {
            List<Resource> vertexShaders = stack(VERTEX);
            if (vertexShaders.isEmpty() || read(vertexShaders.getLast()).contains(MARKER)) {
                return;
            }
            for (Resource shader : vertexShaders) {
                if (read(shader).contains(MARKER)) {
                    program = link(shader.sourcePackId());
                }
            }
        } catch (IOException | ShaderManager.CompilationException | RuntimeException e) {
            AuraMc.LOGGER.warn("Lobby text shader is not available", e);
        }
    }

    private static CompiledShaderProgram link(String packId) throws IOException, ShaderManager.CompilationException {
        ShaderProgramConfig config = ShaderProgramConfig.CODEC
                .parse(JsonOps.INSTANCE, JsonParser.parseString(read(packId, CONFIG)))
                .getOrThrow(IllegalArgumentException::new);
        try (CompiledShader vertex = compile(packId, VERTEX, CompiledShader.Type.VERTEX);
             CompiledShader fragment = compile(packId, FRAGMENT, CompiledShader.Type.FRAGMENT)) {
            CompiledShaderProgram linked = CompiledShaderProgram.link(vertex, fragment,
                    DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP);
            linked.setupUniforms(config.uniforms(), config.samplers());
            return linked;
        }
    }

    private static CompiledShader compile(String packId, String file, CompiledShader.Type type)
            throws IOException, ShaderManager.CompilationException {
        List<String> source = new PackPreprocessor(packId).process(read(packId, file));
        return CompiledShader.compile(ResourceLocation.fromNamespaceAndPath(AuraMc.MOD_ID, "lobby_text"), type,
                String.join("", source));
    }

    private static List<Resource> stack(String file) {
        return Minecraft.getInstance().getResourceManager()
                .getResourceStack(ResourceLocation.withDefaultNamespace("shaders/" + file));
    }

    private static String read(String packId, String file) throws IOException {
        List<Resource> candidates = stack(file);
        for (Resource candidate : candidates) {
            if (candidate.sourcePackId().equals(packId)) {
                return read(candidate);
            }
        }
        if (candidates.isEmpty()) {
            throw new FileNotFoundException(file);
        }
        return read(candidates.getFirst());
    }

    private static String read(Resource resource) throws IOException {
        try (InputStream in = resource.open()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static final class PackPreprocessor extends GlslPreprocessor {

        private final String packId;

        private PackPreprocessor(String packId) {
            this.packId = packId;
        }

        @Override
        public String applyImport(boolean relative, String name) {
            try {
                return read(packId, "include/" + ResourceLocation.parse(name).getPath());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
