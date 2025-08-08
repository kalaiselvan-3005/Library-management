package Com.LibrarySystem.DTO;

import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

public class CapitalizeSerialize extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value != null && !value.isEmpty()) {
            String capitalizedValue = Arrays.stream(value.split("\\s+"))
                                            .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                                            .collect(Collectors.joining(" "));
            gen.writeString(capitalizedValue);
        } else {
            gen.writeString(value);
        }
    }
}
