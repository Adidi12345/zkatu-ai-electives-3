package kz.zkatu.electives.service;

import kz.zkatu.electives.model.Course;
import kz.zkatu.electives.model.RecommendationRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiRecommendationService {

    private final List<Course> catalog;

    public AiRecommendationService() {
        this.catalog = initZkatuCourses();
    }

    private List<Course> initZkatuCourses() {
        return List.of(
            new Course("IT-3401", "Жасанды интеллект және машиналық оқыту негіздері",
                "Ақпараттық технологиялар институты", 5, "5-семестр",
                "Нейрондық желілер, деректерді талдау және Python/Java экожүйесінде интеллектуалды модельдер құру.",
                "AI/ML Engineer, Data Scientist",
                List.of("ai", "data", "programming", "analytics")),

            new Course("IT-3405", "Бұлттық технологиялар және DevOps тәжірибесі",
                "Ақпараттық технологиялар институты", 5, "6-семестр",
                "Docker, Kubernetes, CI/CD процестері және заманауи серверлік инфрақұрылымды басқару.",
                "DevOps Engineer, Cloud Architect",
                List.of("cloud", "programming", "backend", "systems")),

            new Course("AG-3202", "Дәлме-дәл егіншілік және Агро-дрондар",
                "Агротехнологиялық институт", 5, "5-семестр",
                "ГАЖ (GIS) технологиялары, спутниктік мониторинг және ауыл шаруашылығын цифрландыру.",
                "Агро-инженер, Цифрлық агроном",
                List.of("agro", "ai", "iot", "ecology")),

            new Course("PE-3310", "Жасыл энергетика және баламалы қуат көздері",
                "Политехникалық институт", 5, "6-семестр",
                "Батыс Қазақстан өңірінде күн және жел энергетикасы жүйелерін жобалау мен тиімділігін арттыру.",
                "Энергоаудитор, ЖЭК инженері",
                List.of("energy", "ecology", "engineering", "iot")),

            new Course("EC-3108", "Цифрлық экономика және IT-стартаптарды басқару",
                "Экономика және бизнес институты", 5, "5-семестр",
                "MVP құру, венчурлық инвестиция тарту, өнім менеджменті (Product Management) және бизнес-аналитика.",
                "Product Manager, Бизнес-аналитик, Стартап негізін қалаушы",
                List.of("business", "analytics", "management", "startup")),

            new Course("VT-3504", "Биотехнология және тағам қауіпсіздігін бақылау",
                "Ветеринарлық медицина және мал шаруашылығы институты", 5, "6-семестр",
                "Заманауи зертханалық диагностика, сапа стандарттары (ISO/HACCP) және биоқауіпсіздік.",
                "Сапа жөніндегі технолог, Биотехнолог",
                List.of("bio", "ecology", "agro", "analytics")),

            new Course("IT-3412", "Киберқауіпсіздік және ақпаратты қорғау жүйелері",
                "Ақпараттық технологиялар институты", 5, "6-семестр",
                "Желілік қауіпсіздік, криптография негіздері және веб-қосымшалардың осал тұстарын тестілеу.",
                "Ақпараттық қауіпсіздік маманы, Pentester",
                List.of("security", "programming", "backend", "systems")),

            new Course("PE-3315", "Өнеркәсіптік автоматтандыру және IoT (Заттар интернеті)",
                "Политехникалық институт", 5, "5-семестр",
                "Микроконтроллерлер, өндірістік датчиктер және мұнай-газ/агро секторларына арналған ақылды жүйелер.",
                "IoT инженері, Автоматтандыру жөніндегі инженер",
                List.of("iot", "engineering", "programming", "energy"))
        );
    }

    public List<Course> getAllCourses() {
        return catalog;
    }

    public List<Course> recommend(RecommendationRequest req) {
        List<String> userInterests = req.getInterests() != null ? req.getInterests() : List.of();
        String goal = req.getCareerGoal() != null ? req.getCareerGoal().toLowerCase() : "";
        String inst = req.getInstitute() != null ? req.getInstitute() : "";

        return catalog.stream().map(course -> {
            Course copy = new Course(
                course.getCode(), course.getTitle(), course.getInstitute(),
                course.getCredits(), course.getSemester(), course.getDescription(),
                course.getCareerOutcome(), course.getTags()
            );

            int score = 45;
            List<String> reasons = new ArrayList<>();

            if (!inst.isEmpty() && course.getInstitute().equalsIgnoreCase(inst)) {
                score += 20;
                reasons.add("сіздің институтыңыздың бағытына толық сай келеді");
            }

            long matchedTags = course.getTags().stream()
                .filter(userInterests::contains)
                .count();
            if (matchedTags > 0) {
                score += (int) Math.min(25, matchedTags * 12);
                reasons.add("таңдалған қызығушылықтарыңызбен (" + matchedTags + " бағыт) сәйкеседі");
            }

            if (!goal.isBlank()) {
                String combined = (course.getTitle() + " " + course.getDescription() + " " + course.getCareerOutcome()).toLowerCase();
                for (String word : goal.split("\\s+")) {
                    if (word.length() > 3 && combined.contains(word)) {
                        score += 10;
                        reasons.add("«" + word + "» мансаптық мақсатыңызды қолдайды");
                        break;
                    }
                }
            }

            copy.setMatchScore(Math.min(99, score));
            if (reasons.isEmpty()) {
                copy.setAiReason("Пәнаралық дағдыларды кеңейтуге арналған әмбебап курс.");
            } else {
                copy.setAiReason("ЖИ талдауы: Бұл пән " + String.join(" және ", reasons) + ".");
            }
            return copy;
        })
        .sorted(Comparator.comparingInt(Course::getMatchScore).reversed())
        .collect(Collectors.toList());
    }

    public String askAiAdvisor(String question) {
        String q = question.toLowerCase();
        if (q.contains("кредит") || q.contains("неше")) {
            return "Жәңгір хан университетінде (БҚАТУ) әр элективті пән әдетте 5 академиялық кредитті құрайды. Семестр бойынша жалпы жүктемеңіз 30 кредит шамасында болуы тиіс.";
        }
        if (q.contains("it") || q.contains("бағдарлама") || q.contains("ai") || q.contains("жи")) {
            return "Егер IT және бағдарламалау қызықтырса, «Жасанды интеллект және машиналық оқыту» (IT-3401) немесе «Бұлттық технологиялар» (IT-3405) пәндерін таңдауды ұсынамын — еңбек нарығында сұраныс өте жоғары.";
        }
        if (q.contains("агро") || q.contains("ауыл") || q.contains("дрон")) {
            return "Агротехнология бағытында «Дәлме-дәл егіншілік және Агро-дрондар» (AG-3202) пәні үздік таңдау. Онда ГАЖ жүйелері мен заманауи цифрлық технологиялар үйретіледі.";
        }
        if (q.contains("бизнес") || q.contains("стартап") || q.contains("экономика")) {
            return "Өз жобаңызды ашқыңыз келсе, «Цифрлық экономика және IT-стартаптарды басқару» (EC-3108) пәнін таңдаңыз. Мұнда MVP жасау мен өнімді нарыққа шығару оқытылады.";
        }
        if (q.contains("қалай") || q.contains("таңдау") || q.contains("кеңес")) {
            return "Сол жақтағы сауалнамада өз институтыңызды, қызығушылықтарыңызды және болашақ мамандығыңызды жазыңыз. ЖИ алгоритмі сізге ең жоғары сәйкестік (%) беретін пәндерді автоматты түрде іріктеп береді!";
        }
        return "Сұрағыңызға рақмет! БҚАТУ элективті пәндер каталогы бойынша нақты кеңес алу үшін қай бағытты (мысалы: IT, Агро, Энергетика, Бизнес) қарастырып жүргеніңізді жазыңыз.";
    }
}
