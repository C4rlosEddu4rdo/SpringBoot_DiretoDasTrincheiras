package academy.devdojo.primeira_api.commons;

import academy.devdojo.primeira_api.domain.Hero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class HeroUtils {
    public List<Hero> newListOfHeroes() {
        Hero stu = new Hero(2L, "Stu", "Avanço com rastro de fogo");
        var piper = new Hero(1L, "Piper", "Deixar bombas ao pular de paraquedas");
        return new ArrayList<>(List.of(piper, stu));
    }

    public Hero newHeroToSave (){
        return Hero.builder().id(99L).name("Bull").descriptionUltPower("Avancar").build();
    }

}
