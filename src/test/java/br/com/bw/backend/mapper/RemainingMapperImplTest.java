package br.com.bw.backend.mapper;

import br.com.bw.backend.dto.request.AgendamentoPostRequestDTO;
import br.com.bw.backend.dto.request.CadastroPostRequestDTO;
import br.com.bw.backend.dto.response.AssinaturaContratoGetResponseDTO;
import br.com.bw.backend.dto.response.CadastroGetResponseDTO;
import br.com.bw.backend.dto.response.CadastroValidarGetResponseDTO;
import br.com.bw.backend.dto.response.MinhaContaGetResponseDTO;
import br.com.bw.backend.entity.Agendamento;
import br.com.bw.backend.entity.AssinaturaContrato;
import br.com.bw.backend.entity.AssinaturaSignatario;
import br.com.bw.backend.entity.Empresa;
import br.com.bw.backend.entity.LeadInstagram;
import br.com.bw.backend.entity.Projeto;
import br.com.bw.backend.entity.Usuario;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RemainingMapperImplTest {

    @Test
    void agendamentoMapsRequestAndResponse() throws ReflectiveOperationException {
        var mapper = new AgendamentoMapperImpl();

        assertNull(mapper.toEntity(null));
        assertNull(mapper.toResponse(null));
        assertNotNull(mapper.toEntity(newInstance(AgendamentoPostRequestDTO.class)));
        assertNotNull(mapper.toResponse(newInstance(Agendamento.class)));
    }

    @Test
    void cadastroMapsUserLeadAndRequest() throws ReflectiveOperationException {
        var mapper = new CadastroMapperImpl();

        assertNull(mapper.toResponse(null));
        assertNull(mapper.toValidateResponse(null));
        assertNull(mapper.toEntity(null));
        CadastroGetResponseDTO userResponse = mapper.toResponse(newInstance(Usuario.class));
        CadastroValidarGetResponseDTO leadResponse =
                mapper.toValidateResponse(newInstance(LeadInstagram.class));
        Usuario user = mapper.toEntity(newInstance(CadastroPostRequestDTO.class));

        assertNotNull(userResponse);
        assertNotNull(leadResponse);
        assertNotNull(user);
    }

    @Test
    void minhaContaMapsUserAndCompanySummary() throws ReflectiveOperationException {
        var mapper = new MinhaContaMapperImpl();

        assertNull(mapper.toResponse(null));
        assertNull(mapper.toCompanySummary(null));
        MinhaContaGetResponseDTO response = mapper.toResponse(newInstance(Usuario.class));
        MinhaContaGetResponseDTO.EmpresaResumo summary =
                mapper.toCompanySummary(newInstance(Empresa.class));

        assertNotNull(response);
        assertNotNull(summary);
    }

    @Test
    void assinaturaContratoMapsEntitiesAndCollections() throws ReflectiveOperationException {
        var mapper = new AssinaturaContratoMapperImpl();
        AssinaturaContrato contrato = newInstance(AssinaturaContrato.class);
        AssinaturaSignatario signatario = newInstance(AssinaturaSignatario.class);
        Projeto projeto = newInstance(Projeto.class);
        setField(projeto, "id", 42);
        setField(contrato, "projeto", projeto);
        setCollectionFields(contrato, List.of(signatario));

        assertNull(mapper.toAssinaturaContratoGetResponseDTO((AssinaturaContrato) null));
        assertNull(mapper.toAssinaturaSignatarioGetResponseDTO(null));
        assertNull(mapper.toAssinaturaContratoGetResponseDTO((List<AssinaturaContrato>) null));
        assertNull(invokeHelper(mapper, "assinaturaProjetoId", AssinaturaContrato.class,
                newInstance(AssinaturaContrato.class)));
        assertNull(invokeHelper(mapper,
                "assinaturaSignatarioListToAssinaturaSignatarioGetResponseDTOList",
                List.class, null));

        AssinaturaContratoGetResponseDTO contratoResponse =
                mapper.toAssinaturaContratoGetResponseDTO(contrato);
        var signatarioResponse = mapper.toAssinaturaSignatarioGetResponseDTO(signatario);
        List<AssinaturaContratoGetResponseDTO> listResponse =
                mapper.toAssinaturaContratoGetResponseDTO(List.of(contrato));

        assertNotNull(contratoResponse);
        assertNotNull(signatarioResponse);
        assertEquals(1, listResponse.size());
        assertNotNull(listResponse.get(0));
        assertTrue(mapper.toAssinaturaContratoGetResponseDTO(List.of()).isEmpty());
    }

    private static <T> T newInstance(Class<T> type) throws ReflectiveOperationException {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Constructor<?> constructor = Arrays.stream(constructors)
                .filter(candidate -> candidate.getParameterCount() == 0)
                .findFirst()
                .orElseGet(() -> Arrays.stream(constructors)
                        .min((left, right) -> Integer.compare(
                                left.getParameterCount(), right.getParameterCount()))
                        .orElseThrow());
        if (!constructor.canAccess(null)) {
            constructor.setAccessible(true);
        }

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return type.cast(constructor.newInstance(arguments));
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return false;
        if (type == char.class) return '\0';
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0F;
        if (type == double.class) return 0D;
        throw new IllegalArgumentException("Unsupported primitive type: " + type);
    }

    private static void setCollectionFields(Object target, List<?> values)
            throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())) {
                    if (!field.canAccess(target)) {
                        field.setAccessible(true);
                    }
                    field.set(target, new ArrayList<>(values));
                }
            }
        }
    }

    private static void setField(Object target, String name, Object value)
            throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                if (!field.canAccess(target)) {
                    field.setAccessible(true);
                }
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object invokeHelper(Object target, String name, Class<?> parameterType,
                                       Object argument) throws ReflectiveOperationException {
        var method = target.getClass().getDeclaredMethod(name, parameterType);
        method.setAccessible(true);
        return method.invoke(target, argument);
    }
}
