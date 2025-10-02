package uz.jdbc.cpostbot.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pair<X,Y> {
    private X auto;
    private Y avia;
}
