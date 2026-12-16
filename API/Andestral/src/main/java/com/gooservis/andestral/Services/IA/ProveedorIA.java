package com.gooservis.andestral.Services.IA;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProveedorIA {

    public Cerebro abrir(String motor, Cerebro.Encargo encargo) {
        return "openai".equals(motor) ? new CerebroOpenAI(encargo) : new CerebroClaude(encargo);
    }

    public List<String> modelos(String motor, String clave) {
        try {
            return "openai".equals(motor) ? CerebroOpenAI.modelos(clave) : CerebroClaude.modelos(clave);
        } catch (IllegalStateException error) {
            throw new IllegalArgumentException(error.getMessage());
        } catch (RuntimeException error) {
            throw new IllegalArgumentException("La API key no fue aceptada. Revísala e inténtalo de nuevo.");
        }
    }
}
