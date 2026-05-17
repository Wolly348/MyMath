package org.nagurnyi.mymath.config;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.entity.Difficulty;
import org.nagurnyi.mymath.entity.PlacementAnswerOption;
import org.nagurnyi.mymath.entity.PlacementQuestion;
import org.nagurnyi.mymath.entity.Topic;
import org.nagurnyi.mymath.repository.PlacementAnswerOptionRepository;
import org.nagurnyi.mymath.repository.PlacementQuestionRepository;
import org.nagurnyi.mymath.repository.TopicRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import org.springframework.core.annotation.Order;

import java.util.List;

@Component
@RequiredArgsConstructor
@Order(2)
public class PlacementQuestionSeeder implements CommandLineRunner {

    private final TopicRepository topicRepository;
    private final PlacementQuestionRepository placementQuestionRepository;
    private final PlacementAnswerOptionRepository placementAnswerOptionRepository;

    @Override
    public void run(String... args) {
        if (placementQuestionRepository.count() > 0) {
            return;
        }

        seedQuestions();
    }

    private void seedQuestions() {
        for (QuestionData data : DATA) {
            Topic topic = topicRepository.findAll()
                    .stream()
                    .filter(t -> t.getName().equals(data.topicName()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Тему не знайдено: " + data.topicName()));

            PlacementQuestion question = PlacementQuestion.builder()
                    .topic(topic)
                    .gradeLevel(data.gradeLevel())
                    .difficulty(data.difficulty())
                    .questionText(data.questionText())
                    .createdAt(LocalDateTime.now())
                    .build();

            PlacementQuestion savedQuestion = placementQuestionRepository.save(question);

            saveOption(savedQuestion, data.optionA(), data.correctAnswer().equals("A"));
            saveOption(savedQuestion, data.optionB(), data.correctAnswer().equals("B"));
            saveOption(savedQuestion, data.optionC(), data.correctAnswer().equals("C"));
            saveOption(savedQuestion, data.optionD(), data.correctAnswer().equals("D"));
        }
    }

    private void saveOption(PlacementQuestion question, String optionText, boolean correct) {
        PlacementAnswerOption option = PlacementAnswerOption.builder()
                .placementQuestion(question)
                .optionText(optionText)
                .isCorrect(correct)
                .build();

        placementAnswerOptionRepository.save(option);
    }

    private record QuestionData(
            String topicName,
            Integer gradeLevel,
            Difficulty difficulty,
            String questionText,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            String correctAnswer
    ) {}

    private static final List<QuestionData> DATA = List.of(

            // 1. Звичайні та десяткові дроби, 6 клас

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.LOW,
                    "Обчисліть: 1/2 + 1/4",
                    "1/6",
                    "2/6",
                    "3/4",
                    "1/8",
                    "C"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.LOW,
                    "Обчисліть: 0,3 + 0,25",
                    "0,28",
                    "0,55",
                    "0,52",
                    "0,35",
                    "B"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.LOW,
                    "Який дріб дорівнює числу 0,5?",
                    "1/2",
                    "1/3",
                    "2/5",
                    "5/1",
                    "A"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.LOW,
                    "Обчисліть: 3/5 - 1/5",
                    "2/5",
                    "4/5",
                    "2/10",
                    "1/5",
                    "A"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.LOW,
                    "Обчисліть: 2,4 · 10",
                    "2,40",
                    "24",
                    "0,24",
                    "240",
                    "B"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.MEDIUM,
                    "Обчисліть: 3/4 + 2/3",
                    "5/7",
                    "17/12",
                    "6/7",
                    "13/12",
                    "B"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.MEDIUM,
                    "Обчисліть: 2,7 - 1,85",
                    "0,75",
                    "0,85",
                    "1,15",
                    "0,95",
                    "B"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.MEDIUM,
                    "Обчисліть: 5/6 · 3/10",
                    "1/4",
                    "15/60",
                    "3/16",
                    "2/5",
                    "A"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.MEDIUM,
                    "Обчисліть: 4,8 : 0,6",
                    "0,8",
                    "8",
                    "80",
                    "7,2",
                    "B"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.MEDIUM,
                    "Скоротіть дріб 18/24",
                    "3/4",
                    "2/3",
                    "6/8",
                    "9/12",
                    "A"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.HIGH,
                    "Обчисліть: (2/3 + 1/6) · 3/5",
                    "1/2",
                    "3/5",
                    "5/6",
                    "1/3",
                    "A"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.HIGH,
                    "Обчисліть: 7,2 : 0,12",
                    "6",
                    "60",
                    "600",
                    "0,6",
                    "B"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.HIGH,
                    "Розв’яжіть рівняння: x + 2/5 = 7/10",
                    "1/10",
                    "2/10",
                    "3/10",
                    "5/10",
                    "C"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.HIGH,
                    "Обчисліть: 1,25 · 0,8 + 0,4",
                    "1",
                    "1,2",
                    "1,4",
                    "1,6",
                    "C"
            ),

            new QuestionData(
                    "Звичайні та десяткові дроби",
                    6,
                    Difficulty.HIGH,
                    "У магазині було 12,5 кг яблук. Продали 2/5 усіх яблук. Скільки продали?",
                    "3 кг",
                    "4 кг",
                    "5 кг",
                    "6,25 кг",
                    "C"
            ),

            // 2. Відношення та відсотки, 6 клас

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.LOW,
                    "Знайдіть 10% від 80",
                    "8",
                    "10",
                    "18",
                    "800",
                    "A"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.LOW,
                    "Запишіть 25% у вигляді звичайного дробу",
                    "1/2",
                    "1/4",
                    "1/5",
                    "3/4",
                    "B"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.LOW,
                    "Відношення 6 до 3 дорівнює",
                    "2",
                    "3",
                    "1/2",
                    "9",
                    "A"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.LOW,
                    "Знайдіть 50% від 36",
                    "16",
                    "18",
                    "20",
                    "72",
                    "B"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.LOW,
                    "У класі 20 учнів, 5 з них відмінники. Який це відсоток?",
                    "5%",
                    "20%",
                    "25%",
                    "50%",
                    "C"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.MEDIUM,
                    "Знайдіть число, 20% якого дорівнює 12",
                    "24",
                    "48",
                    "60",
                    "120",
                    "C"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.MEDIUM,
                    "Ціну 200 грн зменшили на 15%. Яка нова ціна?",
                    "170 грн",
                    "175 грн",
                    "185 грн",
                    "215 грн",
                    "A"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.MEDIUM,
                    "Сплав містить 30% міді. Скільки міді у 80 кг сплаву?",
                    "18 кг",
                    "24 кг",
                    "30 кг",
                    "50 кг",
                    "B"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.MEDIUM,
                    "Відношення чисел 12 і 18 у найпростішому вигляді",
                    "2:3",
                    "3:2",
                    "6:9",
                    "12:18",
                    "A"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.MEDIUM,
                    "Знайдіть 35% від 240",
                    "72",
                    "78",
                    "84",
                    "96",
                    "C"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.HIGH,
                    "Після знижки 20% товар коштує 400 грн. Яка початкова ціна?",
                    "480 грн",
                    "500 грн",
                    "520 грн",
                    "600 грн",
                    "B"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.HIGH,
                    "Число збільшили на 25% і отримали 100. Знайдіть початкове число",
                    "75",
                    "80",
                    "90",
                    "125",
                    "B"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.HIGH,
                    "У розчині 12% солі. Скільки солі у 250 г розчину?",
                    "12 г",
                    "24 г",
                    "30 г",
                    "36 г",
                    "C"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.HIGH,
                    "Відношення хлопців до дівчат 3:5. Усього 32 учні. Скільки дівчат?",
                    "12",
                    "16",
                    "20",
                    "24",
                    "C"
            ),

            new QuestionData(
                    "Відношення та відсотки",
                    6,
                    Difficulty.HIGH,
                    "Ціна зросла з 160 до 200 грн. На скільки відсотків вона зросла?",
                    "20%",
                    "25%",
                    "30%",
                    "40%",
                    "B"
            ),

            // 3. Алгебраїчні вирази, 7 клас

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.LOW,
                    "Спростіть: 3x + 5x",
                    "8x",
                    "15x",
                    "2x",
                    "8",
                    "A"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.LOW,
                    "Розв’яжіть рівняння: x + 7 = 15",
                    "x=7",
                    "x=8",
                    "x=9",
                    "x=22",
                    "B"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.LOW,
                    "Обчисліть значення 2a + 3 при a = 4",
                    "8",
                    "10",
                    "11",
                    "14",
                    "C"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.LOW,
                    "Розкрийте дужки: 2(x + 3)",
                    "2x+3",
                    "x+6",
                    "2x+6",
                    "5x",
                    "C"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.LOW,
                    "Який вираз є многочленом?",
                    "1/x",
                    "x^2 + 3x - 1",
                    "√x",
                    "5/x + 2",
                    "B"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.MEDIUM,
                    "Розв’яжіть: 3x - 7 = 11",
                    "x=4",
                    "x=5",
                    "x=6",
                    "x=7",
                    "C"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.MEDIUM,
                    "Розкладіть на множники: 6x + 12",
                    "6(x+2)",
                    "12(x+6)",
                    "x(6+12)",
                    "6x(1+2)",
                    "A"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.MEDIUM,
                    "Спростіть: (x + 4)(x - 4)",
                    "x^2+16",
                    "x^2-16",
                    "2x-8",
                    "x^2-8",
                    "B"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.MEDIUM,
                    "Розв’яжіть: 5(x - 2) = 20",
                    "x=2",
                    "x=4",
                    "x=6",
                    "x=8",
                    "C"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.MEDIUM,
                    "Знайдіть значення виразу x^2 - 2x при x = 5",
                    "10",
                    "15",
                    "20",
                    "25",
                    "B"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.HIGH,
                    "Розв’яжіть: (2x - 7)/5 = 3",
                    "x=8",
                    "x=9",
                    "x=10",
                    "x=11",
                    "D"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.HIGH,
                    "Розкладіть: x^2 - 9",
                    "(x-3)^2",
                    "(x-9)(x+1)",
                    "(x-3)(x+3)",
                    "x(x-9)",
                    "C"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.HIGH,
                    "Спростіть: (x+2)^2 - x^2",
                    "4x+4",
                    "2x+4",
                    "x+4",
                    "4",
                    "A"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.HIGH,
                    "Число збільшили в 3 рази і відняли 5, отримали 16. Знайдіть число",
                    "5",
                    "6",
                    "7",
                    "8",
                    "C"
            ),

            new QuestionData(
                    "Алгебраїчні вирази",
                    7,
                    Difficulty.HIGH,
                    "Розв’яжіть: 4(x - 1) - 2(x + 3) = 8",
                    "x=7",
                    "x=8",
                    "x=9",
                    "x=10",
                    "C"
            ),

            // 4. Найпростіші геометричні фігури, 7 клас

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.LOW,
                    "Скільки прямих можна провести через дві різні точки?",
                    "0",
                    "1",
                    "2",
                    "безліч",
                    "B"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.LOW,
                    "Промінь має",
                    "два кінці",
                    "один кінець",
                    "немає кінців",
                    "три кінці",
                    "B"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.LOW,
                    "Суміжні кути мають суму",
                    "90°",
                    "120°",
                    "180°",
                    "360°",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.LOW,
                    "Вертикальні кути",
                    "рівні",
                    "завжди гострі",
                    "мають суму 90°",
                    "не можуть бути рівними",
                    "A"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.LOW,
                    "Перпендикулярні прямі перетинаються під кутом",
                    "45°",
                    "60°",
                    "90°",
                    "180°",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.MEDIUM,
                    "Один із суміжних кутів 70°. Знайдіть другий",
                    "70°",
                    "90°",
                    "110°",
                    "130°",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.MEDIUM,
                    "Один із вертикальних кутів 125°. Знайдіть протилежний",
                    "55°",
                    "90°",
                    "125°",
                    "180°",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.MEDIUM,
                    "Якщо відповідні кути при двох прямих і січній рівні, то прямі",
                    "перпендикулярні",
                    "паралельні",
                    "збігаються",
                    "мимобіжні",
                    "B"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.MEDIUM,
                    "Довжина AB = 12 см, точка C — середина AB. Знайдіть AC",
                    "4 см",
                    "5 см",
                    "6 см",
                    "8 см",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.MEDIUM,
                    "Внутрішні односторонні кути при паралельних прямих у сумі дають",
                    "90°",
                    "120°",
                    "180°",
                    "360°",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.HIGH,
                    "При паралельних прямих один внутрішній різносторонній кут 68°. Знайдіть другий",
                    "68°",
                    "112°",
                    "90°",
                    "136°",
                    "A"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.HIGH,
                    "Суміжні кути відносяться як 2:3. Знайдіть більший кут",
                    "72°",
                    "90°",
                    "108°",
                    "120°",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.HIGH,
                    "Один із кутів при перетині прямих дорівнює 35°. Знайдіть суміжний",
                    "35°",
                    "55°",
                    "145°",
                    "155°",
                    "C"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.HIGH,
                    "Внутрішні односторонні кути дорівнюють 4x і 5x. Знайдіть x, якщо прямі паралельні",
                    "10°",
                    "20°",
                    "30°",
                    "40°",
                    "B"
            ),

            new QuestionData(
                    "Найпростіші геометричні фігури",
                    7,
                    Difficulty.HIGH,
                    "На прямій точки A, B, C, причому AB=7 см, BC=5 см. Знайдіть AC, якщо B між A і C",
                    "2 см",
                    "5 см",
                    "7 см",
                    "12 см",
                    "D"
            ),

            // 5. Коло та круг, 7 клас

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.LOW,
                    "Діаметр кола дорівнює 10 см. Радіус дорівнює",
                    "5 см",
                    "10 см",
                    "20 см",
                    "2 см",
                    "A"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.LOW,
                    "Хорда — це відрізок, що сполучає",
                    "центр і точку кола",
                    "дві точки кола",
                    "дві точки круга",
                    "дві паралельні прямі",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.LOW,
                    "Формула довжини кола",
                    "πr^2",
                    "2πr",
                    "ab",
                    "4a",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.LOW,
                    "Формула площі круга",
                    "2πr",
                    "πr^2",
                    "πd",
                    "r^2/π",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.LOW,
                    "Найбільша хорда кола — це",
                    "радіус",
                    "діаметр",
                    "дуга",
                    "дотична",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.MEDIUM,
                    "Знайдіть довжину кола з r=3 см, якщо π≈3,14",
                    "9,42 см",
                    "18,84 см",
                    "28,26 см",
                    "6,28 см",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.MEDIUM,
                    "Знайдіть площу круга з r=4 см, якщо π≈3,14",
                    "12,56 см²",
                    "25,12 см²",
                    "50,24 см²",
                    "16 см²",
                    "C"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.MEDIUM,
                    "Діаметр 14 см. Знайдіть площу круга при π=22/7",
                    "154 см²",
                    "44 см²",
                    "196 см²",
                    "77 см²",
                    "A"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.MEDIUM,
                    "Радіус кола 8 см. Діаметр дорівнює",
                    "4 см",
                    "8 см",
                    "16 см",
                    "32 см",
                    "C"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.MEDIUM,
                    "Якщо діаметр збільшити в 2 рази, то радіус",
                    "не зміниться",
                    "збільшиться в 2 рази",
                    "зменшиться в 2 рази",
                    "збільшиться в 4 рази",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.HIGH,
                    "Площа круга 49π см². Знайдіть радіус",
                    "6 см",
                    "7 см",
                    "14 см",
                    "49 см",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.HIGH,
                    "Довжина кола 20π см. Знайдіть радіус",
                    "5 см",
                    "10 см",
                    "20 см",
                    "40 см",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.HIGH,
                    "Радіус круга збільшили в 3 рази. Площа збільшиться у",
                    "3 рази",
                    "6 разів",
                    "9 разів",
                    "12 разів",
                    "C"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.HIGH,
                    "Діаметр кола 18 см. Знайдіть довжину кола у вигляді з π",
                    "9π",
                    "18π",
                    "36π",
                    "81π",
                    "B"
            ),

            new QuestionData(
                    "Коло та круг",
                    7,
                    Difficulty.HIGH,
                    "Площа круга 100π см². Знайдіть діаметр",
                    "10 см",
                    "20 см",
                    "50 см",
                    "100 см",
                    "B"
            ),

            // 6. Трикутники, 7 клас

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.LOW,
                    "Сума кутів трикутника дорівнює",
                    "90°",
                    "120°",
                    "180°",
                    "360°",
                    "C"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.LOW,
                    "Рівнобедрений трикутник має",
                    "усі сторони різні",
                    "дві рівні сторони",
                    "три прямі кути",
                    "немає кутів",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.LOW,
                    "Медіана трикутника сполучає вершину з",
                    "будь-якою точкою сторони",
                    "серединою протилежної сторони",
                    "центром кола",
                    "іншою вершиною",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.LOW,
                    "Бісектриса кута",
                    "ділить кут навпіл",
                    "ділить сторону навпіл",
                    "завжди перпендикулярна стороні",
                    "є стороною",
                    "A"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.LOW,
                    "Висота трикутника проведена",
                    "паралельно стороні",
                    "перпендикулярно до сторони або її продовження",
                    "тільки по медіані",
                    "тільки у рівносторонньому",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.MEDIUM,
                    "Кути трикутника 50° і 60°. Знайдіть третій",
                    "60°",
                    "70°",
                    "80°",
                    "90°",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.MEDIUM,
                    "У рівнобедреному трикутнику кут при вершині 40°. Знайдіть кут при основі",
                    "40°",
                    "60°",
                    "70°",
                    "80°",
                    "C"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.MEDIUM,
                    "Ознака рівності трикутників: дві сторони і кут між ними — це",
                    "ASA",
                    "SAS",
                    "SSS",
                    "AAA",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.MEDIUM,
                    "У рівносторонньому трикутнику кожен кут дорівнює",
                    "30°",
                    "45°",
                    "60°",
                    "90°",
                    "C"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.MEDIUM,
                    "Якщо дві сторони і кут між ними одного трикутника рівні відповідним елементам іншого, то трикутники",
                    "подібні",
                    "рівні",
                    "перпендикулярні",
                    "не пов’язані",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.HIGH,
                    "Кути трикутника відносяться як 2:3:4. Знайдіть найбільший кут",
                    "40°",
                    "60°",
                    "80°",
                    "90°",
                    "C"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.HIGH,
                    "У рівнобедреному трикутнику кут при основі 65°. Знайдіть кут при вершині",
                    "40°",
                    "50°",
                    "65°",
                    "115°",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.HIGH,
                    "Периметр рівнобедреного трикутника 32 см, основа 12 см. Знайдіть бічну сторону",
                    "8 см",
                    "10 см",
                    "12 см",
                    "20 см",
                    "B"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.HIGH,
                    "Центр вписаного кола трикутника — це точка перетину",
                    "медіан",
                    "висот",
                    "бісектрис",
                    "серединних перпендикулярів",
                    "C"
            ),

            new QuestionData(
                    "Трикутники",
                    7,
                    Difficulty.HIGH,
                    "Центр описаного кола трикутника — це точка перетину",
                    "медіан",
                    "бісектрис",
                    "висот",
                    "серединних перпендикулярів",
                    "D"
            ),

            // 7. Функціональні залежності, 8 клас

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.LOW,
                    "Функція — це залежність, за якої кожному x відповідає",
                    "два y",
                    "одне y",
                    "жодного y",
                    "будь-яка кількість y",
                    "B"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.LOW,
                    "Область визначення функції — це множина значень",
                    "y",
                    "x",
                    "коефіцієнтів",
                    "нулів",
                    "B"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.LOW,
                    "Нулі функції — це значення x, при яких",
                    "y=0",
                    "x=0",
                    "y=1",
                    "функція не існує",
                    "A"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.LOW,
                    "Графік y=x^2 — це",
                    "пряма",
                    "гіпербола",
                    "парабола",
                    "коло",
                    "C"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.LOW,
                    "Графік y=1/x — це",
                    "пряма",
                    "парабола",
                    "гіпербола",
                    "відрізок",
                    "C"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.MEDIUM,
                    "Знайдіть f(3), якщо f(x)=2x+1",
                    "5",
                    "6",
                    "7",
                    "8",
                    "C"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.MEDIUM,
                    "Нуль функції y=x-5 дорівнює",
                    "-5",
                    "0",
                    "5",
                    "10",
                    "C"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.MEDIUM,
                    "Область визначення функції y=1/(x-2)",
                    "усі x",
                    "x≠0",
                    "x≠2",
                    "x>2",
                    "C"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.MEDIUM,
                    "Для y=x^2 значення y при x=-4 дорівнює",
                    "-16",
                    "-8",
                    "8",
                    "16",
                    "D"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.MEDIUM,
                    "Для y=1/x значення функції при x=4 дорівнює",
                    "4",
                    "1/4",
                    "-4",
                    "0",
                    "B"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.HIGH,
                    "Знайдіть нулі функції y=x^2-9",
                    "x=3",
                    "x=-3",
                    "x=±3",
                    "нулів немає",
                    "C"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.HIGH,
                    "Область визначення функції y=1/(x+5)",
                    "x≠5",
                    "x≠-5",
                    "x>0",
                    "усі x",
                    "B"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.HIGH,
                    "Як зміниться графік y=x^2, якщо перейти до y=(x-2)^2?",
                    "вгору на 2",
                    "вліво на 2",
                    "вправо на 2",
                    "вниз на 2",
                    "C"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.HIGH,
                    "Знайдіть f(-2), якщо f(x)=x^2+3x",
                    "-2",
                    "2",
                    "10",
                    "-10",
                    "A"
            ),

            new QuestionData(
                    "Функціональні залежності",
                    8,
                    Difficulty.HIGH,
                    "Нуль функції y=3x+12 дорівнює",
                    "4",
                    "-4",
                    "12",
                    "-12",
                    "B"
            ),

            // 8. Раціональні вирази, 8 клас

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.LOW,
                    "Скоротіть: 6x/3x, x≠0",
                    "2",
                    "3",
                    "2x",
                    "x",
                    "A"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.LOW,
                    "Обчисліть: a^2 · a^3",
                    "a^5",
                    "a^6",
                    "a^9",
                    "2a^5",
                    "A"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.LOW,
                    "Степінь a^0 при a≠0 дорівнює",
                    "0",
                    "1",
                    "a",
                    "-1",
                    "B"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.LOW,
                    "Спростіть: x/x, x≠0",
                    "0",
                    "1",
                    "x",
                    "2x",
                    "B"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.LOW,
                    "a^(-2) дорівнює",
                    "a^2",
                    "-a^2",
                    "1/a^2",
                    "1/a",
                    "C"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.MEDIUM,
                    "Спростіть: (x^2 - 4)/(x - 2), x≠2",
                    "x-2",
                    "x+2",
                    "x^2+2",
                    "2x",
                    "B"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.MEDIUM,
                    "Обчисліть: (a^3)^2",
                    "a^5",
                    "a^6",
                    "a^9",
                    "a",
                    "B"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.MEDIUM,
                    "Спростіть: 1/x + 1/x",
                    "1/2x",
                    "2/x",
                    "x/2",
                    "2x",
                    "B"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.MEDIUM,
                    "Спростіть: x^2/x^5, x≠0",
                    "x^3",
                    "1/x^3",
                    "x^7",
                    "1/x^7",
                    "B"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.MEDIUM,
                    "Спростіть: (3a/5) · (10/a), a≠0",
                    "2",
                    "3",
                    "6",
                    "30a",
                    "C"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.HIGH,
                    "Спростіть: (x^2-9)/(x^2+6x+9), x≠-3",
                    "(x-3)/(x+3)",
                    "(x+3)/(x-3)",
                    "x-3",
                    "1",
                    "A"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.HIGH,
                    "Спростіть: (a^(-2) · a^5)/a",
                    "a^2",
                    "a^3",
                    "a^4",
                    "1/a^2",
                    "A"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.HIGH,
                    "Виконайте ділення: (x^2-4)/(x+2) : (x-2), x≠±2",
                    "1",
                    "x+2",
                    "1/(x+2)",
                    "x-2",
                    "A"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.HIGH,
                    "Спростіть: 2/x + 3/(2x), x≠0",
                    "5/(2x)",
                    "7/(2x)",
                    "5x/2",
                    "1/(5x)",
                    "B"
            ),

            new QuestionData(
                    "Раціональні вирази",
                    8,
                    Difficulty.HIGH,
                    "Спростіть: (x^2/(x-1)) · ((x-1)/x), x≠0,1",
                    "x",
                    "x^2",
                    "1",
                    "x-1",
                    "A"
            ),

            // 9. Прямокутні трикутники, 8 клас

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.LOW,
                    "У прямокутному трикутнику один кут дорівнює",
                    "30°",
                    "60°",
                    "90°",
                    "180°",
                    "C"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.LOW,
                    "Теорема Піфагора: c^2 =",
                    "a^2-b^2",
                    "a^2+b^2",
                    "2ab",
                    "a+b",
                    "B"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.LOW,
                    "Синус гострого кута — це відношення",
                    "прилеглого катета до гіпотенузи",
                    "протилежного катета до гіпотенузи",
                    "катета до катета",
                    "гіпотенузи до катета",
                    "B"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.LOW,
                    "Косинус гострого кута — це відношення",
                    "прилеглого катета до гіпотенузи",
                    "протилежного катета до гіпотенузи",
                    "гіпотенузи до катета",
                    "суми катетів",
                    "A"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.LOW,
                    "Гіпотенуза — це сторона, що лежить навпроти",
                    "гострого кута",
                    "прямого кута",
                    "найменшого кута",
                    "будь-якого кута",
                    "B"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.MEDIUM,
                    "Катети 3 і 4. Знайдіть гіпотенузу",
                    "5",
                    "6",
                    "7",
                    "12",
                    "A"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.MEDIUM,
                    "Гіпотенуза 13, катет 5. Знайдіть другий катет",
                    "8",
                    "10",
                    "12",
                    "18",
                    "C"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.MEDIUM,
                    "У трикутнику sin A = 3/5. Якщо гіпотенуза 10, протилежний катет дорівнює",
                    "3",
                    "5",
                    "6",
                    "8",
                    "C"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.MEDIUM,
                    "У прямокутному трикутнику один гострий кут 35°. Інший гострий кут",
                    "35°",
                    "45°",
                    "55°",
                    "65°",
                    "C"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.MEDIUM,
                    "Катети рівні 6 і 8. Гіпотенуза дорівнює",
                    "10",
                    "12",
                    "14",
                    "48",
                    "A"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.HIGH,
                    "Гіпотенуза 25, один катет 7. Знайдіть другий катет",
                    "18",
                    "20",
                    "24",
                    "26",
                    "C"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.HIGH,
                    "Якщо sin A = 0,6, то cos A для гострого кута дорівнює",
                    "0,4",
                    "0,6",
                    "0,8",
                    "1",
                    "C"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.HIGH,
                    "Катет, прилеглий до кута A, дорівнює 12, гіпотенуза 13. cos A =",
                    "5/13",
                    "12/13",
                    "13/12",
                    "1/12",
                    "B"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.HIGH,
                    "Ознака рівності прямокутних трикутників: катет і гіпотенуза одного дорівнюють відповідним елементам іншого. Трикутники",
                    "подібні",
                    "рівні",
                    "не рівні",
                    "рівносторонні",
                    "B"
            ),

            new QuestionData(
                    "Прямокутні трикутники",
                    8,
                    Difficulty.HIGH,
                    "У прямокутному трикутнику катети відносяться як 3:4, гіпотенуза 20. Менший катет дорівнює",
                    "9",
                    "12",
                    "15",
                    "16",
                    "B"
            ),

            // 10. Чотирикутники, 8 клас

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.LOW,
                    "Паралелограм має",
                    "одну пару паралельних сторін",
                    "дві пари паралельних сторін",
                    "жодної паралельної сторони",
                    "три сторони",
                    "B"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.LOW,
                    "У прямокутника всі кути",
                    "гострі",
                    "тупі",
                    "прямі",
                    "різні",
                    "C"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.LOW,
                    "Площа прямокутника дорівнює",
                    "a+b",
                    "2(a+b)",
                    "ab",
                    "a^2+b^2",
                    "C"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.LOW,
                    "Ромб — це паралелограм, у якого",
                    "усі сторони рівні",
                    "усі кути прямі",
                    "діагоналі рівні",
                    "немає паралельних сторін",
                    "A"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.LOW,
                    "Трапеція має",
                    "дві пари паралельних сторін",
                    "одну пару паралельних сторін",
                    "усі сторони рівні",
                    "три діагоналі",
                    "B"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.MEDIUM,
                    "Площа паралелограма зі стороною 10 і висотою 6 дорівнює",
                    "16",
                    "30",
                    "60",
                    "100",
                    "C"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.MEDIUM,
                    "Площа трапеції з основами 8 і 12 та висотою 5 дорівнює",
                    "40",
                    "50",
                    "60",
                    "100",
                    "B"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.MEDIUM,
                    "У паралелограмі один кут 70°. Сусідній кут",
                    "70°",
                    "90°",
                    "110°",
                    "140°",
                    "C"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.MEDIUM,
                    "Діагоналі прямокутника",
                    "перпендикулярні",
                    "рівні",
                    "не перетинаються",
                    "завжди є бісектрисами",
                    "B"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.MEDIUM,
                    "Площа ромба з діагоналями 10 і 12 дорівнює",
                    "30",
                    "60",
                    "120",
                    "22",
                    "B"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.HIGH,
                    "Сторони прямокутника 7 і 11. Знайдіть площу",
                    "18",
                    "36",
                    "77",
                    "121",
                    "C"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.HIGH,
                    "Висота паралелограма 9, площа 72. Знайдіть основу",
                    "6",
                    "8",
                    "9",
                    "12",
                    "B"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.HIGH,
                    "У трапеції середня лінія 15, висота 4. Знайдіть площу",
                    "30",
                    "45",
                    "60",
                    "75",
                    "C"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.HIGH,
                    "Якщо у паралелограмі діагоналі рівні, то це",
                    "ромб",
                    "прямокутник",
                    "трапеція",
                    "довільний чотирикутник",
                    "B"
            ),

            new QuestionData(
                    "Чотирикутники",
                    8,
                    Difficulty.HIGH,
                    "Якщо у паралелограмі діагоналі перпендикулярні, то це",
                    "прямокутник",
                    "ромб",
                    "трапеція",
                    "квадрат обов’язково",
                    "B"
            ),

            // 11. Системи рівнянь з двома змінними, 8 клас

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.LOW,
                    "Розв’язок системи рівнянь з двома змінними — це",
                    "одне число",
                    "пара чисел",
                    "тільки x",
                    "тільки y",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.LOW,
                    "Яка пара є розв’язком рівняння x+y=5?",
                    "(2;3)",
                    "(5;5)",
                    "(1;5)",
                    "(0;6)",
                    "A"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.LOW,
                    "У методі підстановки одну змінну",
                    "додають",
                    "виражають через іншу",
                    "видаляють",
                    "множать на 0",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.LOW,
                    "Графіком лінійного рівняння з двома змінними є",
                    "точка",
                    "пряма",
                    "парабола",
                    "коло",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.LOW,
                    "Система x=2, y=3 має розв’язок",
                    "(3;2)",
                    "(2;3)",
                    "(2;2)",
                    "(3;3)",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.MEDIUM,
                    "Розв’яжіть систему: x+y=7, x-y=1",
                    "(3;4)",
                    "(4;3)",
                    "(5;2)",
                    "(2;5)",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.MEDIUM,
                    "Розв’яжіть систему: y=2x, x+y=9",
                    "(2;4)",
                    "(3;6)",
                    "(4;8)",
                    "(6;3)",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.MEDIUM,
                    "Розв’яжіть систему: x+y=10, y=4",
                    "(4;6)",
                    "(6;4)",
                    "(10;4)",
                    "(4;10)",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.MEDIUM,
                    "Метод додавання зручний, коли коефіцієнти при одній змінній",
                    "рівні або протилежні",
                    "усі нульові",
                    "дробові",
                    "однакові з вільними членами",
                    "A"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.MEDIUM,
                    "Розв’яжіть систему: 2x+y=8, y=2",
                    "(2;2)",
                    "(3;2)",
                    "(4;2)",
                    "(5;2)",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.HIGH,
                    "Розв’яжіть систему: 2x+3y=12, x-y=1",
                    "(3;2)",
                    "(2;1)",
                    "(1;0)",
                    "(4;1)",
                    "A"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.HIGH,
                    "Розв’яжіть систему: 3x-y=5, x+y=7",
                    "(2;5)",
                    "(3;4)",
                    "(4;3)",
                    "(5;2)",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.HIGH,
                    "За два олівці і три ручки заплатили 31 грн, а за два олівці і одну ручку — 17 грн. Скільки коштує ручка?",
                    "5 грн",
                    "6 грн",
                    "7 грн",
                    "8 грн",
                    "C"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.HIGH,
                    "Система має безліч розв’язків, якщо її рівняння задають",
                    "паралельні прямі",
                    "одну і ту саму пряму",
                    "перпендикулярні прямі",
                    "коло",
                    "B"
            ),

            new QuestionData(
                    "Системи рівнянь з двома змінними",
                    8,
                    Difficulty.HIGH,
                    "Розв’яжіть систему: x+2y=11, 3x-2y=9",
                    "(4;3,5)",
                    "(5;3)",
                    "(6;2,5)",
                    "(3;4)",
                    "B"
            ),

            // 12. Квадратні рівняння, 8 клас

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.LOW,
                    "Квадратне рівняння має вигляд",
                    "ax+b=0",
                    "ax^2+bx+c=0",
                    "a/x=b",
                    "x+y=0",
                    "B"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.LOW,
                    "Знайдіть √49",
                    "6",
                    "7",
                    "8",
                    "9",
                    "B"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.LOW,
                    "Розв’яжіть x^2=25",
                    "x=5",
                    "x=-5",
                    "x=±5",
                    "немає розв’язків",
                    "C"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.LOW,
                    "Дискримінант позначають літерою",
                    "S",
                    "D",
                    "P",
                    "V",
                    "B"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.LOW,
                    "Якщо D<0, квадратне рівняння має",
                    "два корені",
                    "один корінь",
                    "жодного дійсного кореня",
                    "безліч коренів",
                    "C"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.MEDIUM,
                    "Розв’яжіть x^2 - 9 = 0",
                    "x=9",
                    "x=±3",
                    "x=3",
                    "x=-9",
                    "B"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.MEDIUM,
                    "Знайдіть D для x^2 - 5x + 6 = 0",
                    "1",
                    "5",
                    "25",
                    "49",
                    "A"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.MEDIUM,
                    "Розв’яжіть x^2 - 5x + 6 = 0",
                    "2 і 3",
                    "1 і 6",
                    "-2 і -3",
                    "0 і 6",
                    "A"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.MEDIUM,
                    "Розв’яжіть x^2 + 4x + 4 = 0",
                    "x=2",
                    "x=-2",
                    "x=±2",
                    "немає коренів",
                    "B"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.MEDIUM,
                    "Знайдіть √0,81",
                    "0,09",
                    "0,9",
                    "9",
                    "0,81",
                    "B"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.HIGH,
                    "Розв’яжіть 2x^2 - 8 = 0",
                    "x=±2",
                    "x=2",
                    "x=±4",
                    "x=4",
                    "A"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.HIGH,
                    "Розв’яжіть x^2 - 2x - 15 = 0",
                    "-3 і 5",
                    "3 і -5",
                    "1 і 15",
                    "немає коренів",
                    "A"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.HIGH,
                    "Знайдіть корені x^2 + 6x + 5 = 0",
                    "-1 і -5",
                    "1 і 5",
                    "-2 і -3",
                    "немає",
                    "A"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.HIGH,
                    "Сума коренів рівняння x^2 - 7x + 10 = 0 дорівнює",
                    "-7",
                    "7",
                    "10",
                    "-10",
                    "B"
            ),

            new QuestionData(
                    "Квадратні рівняння",
                    8,
                    Difficulty.HIGH,
                    "Добуток коренів рівняння x^2 - 7x + 10 = 0 дорівнює",
                    "-7",
                    "7",
                    "10",
                    "-10",
                    "C"
            ),

            // 13. Нерівності, 9 клас

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.LOW,
                    "Розв’яжіть: x > 5",
                    "(-∞;5)",
                    "(5;+∞)",
                    "[5;+∞)",
                    "(-∞;5]",
                    "B"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.LOW,
                    "Розв’яжіть: x + 3 < 7",
                    "x<4",
                    "x>4",
                    "x<10",
                    "x>10",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.LOW,
                    "Якщо обидві частини нерівності помножити на від’ємне число, знак",
                    "не зміниться",
                    "зникне",
                    "зміниться на протилежний",
                    "стане рівністю",
                    "C"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.LOW,
                    "Розв’яжіть: 2x ≥ 10",
                    "x≥5",
                    "x≤5",
                    "x≥20",
                    "x≤20",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.LOW,
                    "Яке число належить проміжку (-2; 3)?",
                    "-3",
                    "-2",
                    "0",
                    "3",
                    "C"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.MEDIUM,
                    "Розв’яжіть: 3x - 4 > 8",
                    "x>4",
                    "x<4",
                    "x>12",
                    "x<12",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.MEDIUM,
                    "Розв’яжіть: -2x ≤ 6",
                    "x≤-3",
                    "x≥-3",
                    "x≤3",
                    "x≥3",
                    "B"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.MEDIUM,
                    "Розв’яжіть: (x-2)(x+3)>0",
                    "(-3;2)",
                    "(-∞;-3)∪(2;+∞)",
                    "(-∞;2)",
                    "(3;+∞)",
                    "B"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.MEDIUM,
                    "Розв’яжіть: x^2 - 9 ≤ 0",
                    "[-3;3]",
                    "(-∞;-3]∪[3;+∞)",
                    "(-3;3)",
                    "усі x",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.MEDIUM,
                    "Розв’яжіть: x/2 + 1 ≥ 4",
                    "x≥6",
                    "x≤6",
                    "x≥10",
                    "x≤10",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.HIGH,
                    "Розв’яжіть: (x-1)/(x+2) > 0",
                    "(-∞;-2)∪(1;+∞)",
                    "(-2;1)",
                    "(-∞;1)",
                    "(-2;+∞)",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.HIGH,
                    "Розв’яжіть: (x+4)(x-5) ≤ 0",
                    "[-4;5]",
                    "(-∞;-4]∪[5;+∞)",
                    "(-4;5)",
                    "[5;+∞)",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.HIGH,
                    "Розв’яжіть: x^2 - 5x + 6 > 0",
                    "(2;3)",
                    "(-∞;2)∪(3;+∞)",
                    "[2;3]",
                    "усі x",
                    "B"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.HIGH,
                    "Розв’яжіть: (x-3)/(x-1) ≥ 0",
                    "(-∞;1)∪[3;+∞)",
                    "(-∞;1]∪[3;+∞)",
                    "(1;3)",
                    "[1;3]",
                    "A"
            ),

            new QuestionData(
                    "Нерівності",
                    9,
                    Difficulty.HIGH,
                    "Розв’яжіть: -x^2 + 4 ≥ 0",
                    "[-2;2]",
                    "(-∞;-2]∪[2;+∞)",
                    "(-2;2)",
                    "усі x",
                    "A"
            ),

            // 14. Квадратні функції, 9 клас

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.LOW,
                    "Графік квадратичної функції — це",
                    "пряма",
                    "парабола",
                    "гіпербола",
                    "коло",
                    "B"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.LOW,
                    "Для y=x^2 вершина параболи має координати",
                    "(0;0)",
                    "(1;0)",
                    "(0;1)",
                    "(1;1)",
                    "A"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.LOW,
                    "Якщо a>0 у y=ax^2+bx+c, гілки параболи напрямлені",
                    "вниз",
                    "вгору",
                    "вліво",
                    "вправо",
                    "B"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.LOW,
                    "Функція y=(x-3)^2 має вершину",
                    "(3;0)",
                    "(-3;0)",
                    "(0;3)",
                    "(0;-3)",
                    "A"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.LOW,
                    "Функція y=x^2+5 — це y=x^2, зсунута",
                    "вниз на 5",
                    "вгору на 5",
                    "вправо на 5",
                    "вліво на 5",
                    "B"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.MEDIUM,
                    "Знайдіть вершину y=(x+2)^2-4",
                    "(2;-4)",
                    "(-2;-4)",
                    "(-2;4)",
                    "(2;4)",
                    "B"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.MEDIUM,
                    "Знайдіть нулі y=x^2-16",
                    "±4",
                    "4",
                    "-4",
                    "нулів немає",
                    "A"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.MEDIUM,
                    "Для y=-x^2 гілки параболи напрямлені",
                    "вгору",
                    "вниз",
                    "вправо",
                    "вліво",
                    "B"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.MEDIUM,
                    "Вершина y=x^2-6x+9 має координати",
                    "(3;0)",
                    "(-3;0)",
                    "(0;3)",
                    "(6;9)",
                    "A"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.MEDIUM,
                    "Функція y=2x^2 порівняно з y=x^2 є",
                    "ширшою",
                    "вужчою",
                    "зсунута вгору",
                    "зсунута вправо",
                    "B"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть вершину y=x^2-4x+1",
                    "(2;-3)",
                    "(-2;-3)",
                    "(4;1)",
                    "(2;3)",
                    "A"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть нулі y=x^2-2x-8",
                    "-2 і 4",
                    "2 і -4",
                    "-4 і -2",
                    "немає",
                    "A"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.HIGH,
                    "Область значень y=(x-1)^2+3",
                    "y≥3",
                    "y≤3",
                    "y≥1",
                    "усі y",
                    "A"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.HIGH,
                    "Область значень y=-(x+2)^2+5",
                    "y≥5",
                    "y≤5",
                    "y≥-2",
                    "усі y",
                    "B"
            ),

            new QuestionData(
                    "Квадратні функції",
                    9,
                    Difficulty.HIGH,
                    "Як зміниться y=x^2 при переході до y=5(x-1)^2+2?",
                    "вправо 1, вгору 2, вужча",
                    "вліво 1, вгору 2, ширша",
                    "вправо 5, вниз 2",
                    "тільки вгору 2",
                    "A"
            ),

            // 15. Числові послідовності, 9 клас

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.LOW,
                    "Арифметична прогресія має сталу",
                    "суму",
                    "різницю",
                    "частку",
                    "площу",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.LOW,
                    "Геометрична прогресія має сталий",
                    "добуток",
                    "знаменник",
                    "периметр",
                    "кут",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.LOW,
                    "У послідовності 2, 5, 8, 11 різниця дорівнює",
                    "2",
                    "3",
                    "5",
                    "8",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.LOW,
                    "Наступний член послідовності 3, 6, 12, 24 — це",
                    "30",
                    "36",
                    "48",
                    "72",
                    "C"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.LOW,
                    "Формула n-го члена арифметичної прогресії",
                    "a_n=a_1+(n-1)d",
                    "a_n=a_1q^(n-1)",
                    "S=ab",
                    "c^2=a^2+b^2",
                    "A"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.MEDIUM,
                    "Знайдіть 10-й член арифметичної прогресії: a1=2, d=3",
                    "27",
                    "29",
                    "30",
                    "32",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.MEDIUM,
                    "Знайдіть 5-й член геометричної прогресії: b1=3, q=2",
                    "24",
                    "32",
                    "48",
                    "96",
                    "C"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.MEDIUM,
                    "Сума перших 5 членів арифметичної прогресії 1,3,5,... дорівнює",
                    "15",
                    "20",
                    "25",
                    "30",
                    "C"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.MEDIUM,
                    "У прогресії 10, 7, 4,... різниця дорівнює",
                    "3",
                    "-3",
                    "7",
                    "-7",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.MEDIUM,
                    "У геометричній прогресії 5, 15, 45,... знаменник дорівнює",
                    "2",
                    "3",
                    "5",
                    "10",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть a1, якщо a7=20, d=3",
                    "2",
                    "5",
                    "8",
                    "11",
                    "A"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть суму перших 10 членів арифметичної прогресії, якщо a1=4, a10=31",
                    "150",
                    "160",
                    "175",
                    "180",
                    "C"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть q, якщо b1=2, b4=54",
                    "2",
                    "3",
                    "4",
                    "6",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.HIGH,
                    "У арифметичній прогресії a1=5, d=-2. Знайдіть a8",
                    "-7",
                    "-9",
                    "19",
                    "21",
                    "B"
            ),

            new QuestionData(
                    "Числові послідовності",
                    9,
                    Difficulty.HIGH,
                    "Сума перших 4 членів геометричної прогресії 1,2,4,8 дорівнює",
                    "12",
                    "14",
                    "15",
                    "16",
                    "C"
            ),

            // 16. Розв’язування трикутників, 9 клас

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.LOW,
                    "Теорема синусів пов’язує сторони трикутника з",
                    "косинусами кутів",
                    "синусами кутів",
                    "площами",
                    "медіанами",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.LOW,
                    "Теорема косинусів є узагальненням теореми",
                    "Фалеса",
                    "Піфагора",
                    "Вієта",
                    "синусів",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.LOW,
                    "Площа трикутника за двома сторонами і кутом між ними дорівнює",
                    "ab",
                    "1/2 ab sin C",
                    "a+b+c",
                    "abc",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.LOW,
                    "Якщо кут між сторонами 90°, теорема косинусів переходить у",
                    "теорему синусів",
                    "теорему Піфагора",
                    "формулу Герона",
                    "прогресію",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.LOW,
                    "У трикутнику проти більшої сторони лежить",
                    "менший кут",
                    "більший кут",
                    "прямий кут завжди",
                    "рівний кут",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.MEDIUM,
                    "Знайдіть площу трикутника, якщо a=6, b=8, кут між ними 90°",
                    "14",
                    "24",
                    "48",
                    "96",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.MEDIUM,
                    "За теоремою косинусів c^2 =",
                    "a^2+b^2-2ab cos C",
                    "a^2+b^2+2ab cos C",
                    "a+b-2ab",
                    "a^2-b^2",
                    "A"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.MEDIUM,
                    "Якщо a/sin A = 10 і sin A=0,5, то a =",
                    "2",
                    "5",
                    "10",
                    "20",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.MEDIUM,
                    "Знайдіть площу, якщо a=10, b=12, sin C=1/2",
                    "30",
                    "60",
                    "120",
                    "240",
                    "A"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.MEDIUM,
                    "Якщо сторони 5 і 7, кут між ними 60°, то третя сторона c задовольняє c^2 =",
                    "25+49-35",
                    "25+49+35",
                    "25-49",
                    "5+7-60",
                    "A"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть сторону c: a=7, b=9, C=60°",
                    "√67",
                    "√95",
                    "8",
                    "10",
                    "A"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.HIGH,
                    "Площа трикутника 24, сторони a=8, b=12. Знайдіть sin C",
                    "1/4",
                    "1/2",
                    "2/3",
                    "1",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.HIGH,
                    "Якщо a/sin A = b/sin B і a>b, то",
                    "A<B",
                    "A>B",
                    "A=B",
                    "неможливо визначити",
                    "B"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть c^2, якщо a=4, b=5, cos C=0,6",
                    "17",
                    "21",
                    "25",
                    "41",
                    "A"
            ),

            new QuestionData(
                    "Розв’язування трикутників",
                    9,
                    Difficulty.HIGH,
                    "Для сторін 6, 8 і кута між ними 120° знайдіть c^2",
                    "28",
                    "52",
                    "76",
                    "148",
                    "D"
            ),

            // 17. Декартова система координат, 9 клас

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.LOW,
                    "Точка з координатами (0;0) називається",
                    "вершина",
                    "початок координат",
                    "центр кола",
                    "середина",
                    "B"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.LOW,
                    "Відстань між точками (0;0) і (3;4) дорівнює",
                    "5",
                    "7",
                    "12",
                    "25",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.LOW,
                    "Рівняння прямої має вигляд",
                    "y=kx+b",
                    "x^2+y^2=r^2",
                    "S=ab",
                    "a_n=a_1+d",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.LOW,
                    "Точка (2;3) має абсцису",
                    "2",
                    "3",
                    "5",
                    "1",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.LOW,
                    "Точка (2;3) має ординату",
                    "2",
                    "3",
                    "5",
                    "1",
                    "B"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.MEDIUM,
                    "Знайдіть відстань між A(1;2) і B(4;6)",
                    "3",
                    "4",
                    "5",
                    "7",
                    "C"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.MEDIUM,
                    "Рівняння кола з центром у початку координат і радіусом 5",
                    "x+y=5",
                    "x^2+y^2=25",
                    "y=5x",
                    "x^2-y^2=25",
                    "B"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.MEDIUM,
                    "Середина відрізка A(2;4), B(6;8) має координати",
                    "(4;6)",
                    "(8;12)",
                    "(2;2)",
                    "(6;4)",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.MEDIUM,
                    "Пряма y=2x+1 перетинає вісь Oy у точці",
                    "(1;0)",
                    "(0;1)",
                    "(2;1)",
                    "(0;2)",
                    "B"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.MEDIUM,
                    "Кутовий коефіцієнт прямої y=-3x+4 дорівнює",
                    "-3",
                    "3",
                    "4",
                    "-4",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть рівняння прямої з k=2, що проходить через (0;5)",
                    "y=2x+5",
                    "y=5x+2",
                    "y=2x-5",
                    "y=5",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.HIGH,
                    "Відстань між (-1;2) і (2;-2)",
                    "3",
                    "4",
                    "5",
                    "7",
                    "C"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.HIGH,
                    "Рівняння кола з центром (1;-2) і радіусом 3",
                    "(x-1)^2+(y+2)^2=9",
                    "(x+1)^2+(y-2)^2=9",
                    "x^2+y^2=9",
                    "(x-1)^2+(y+2)^2=3",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.HIGH,
                    "Середина відрізка A(-2;5), B(4;-1)",
                    "(1;2)",
                    "(2;1)",
                    "(-3;6)",
                    "(6;-6)",
                    "A"
            ),

            new QuestionData(
                    "Декартова система координат",
                    9,
                    Difficulty.HIGH,
                    "Яка точка належить прямій y=3x-1?",
                    "(1;2)",
                    "(2;4)",
                    "(0;1)",
                    "(3;7)",
                    "A"
            ),

            // 18. Вектори, 9 клас

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.LOW,
                    "Вектор має",
                    "тільки довжину",
                    "напрям і довжину",
                    "тільки напрям",
                    "площу",
                    "B"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.LOW,
                    "Нульовий вектор має довжину",
                    "0",
                    "1",
                    "-1",
                    "будь-яку",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.LOW,
                    "Правило трикутника використовується для",
                    "додавання векторів",
                    "множення чисел",
                    "побудови кола",
                    "знаходження площі",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.LOW,
                    "Протилежні вектори мають",
                    "однаковий напрям",
                    "різну довжину",
                    "однакову довжину і протилежні напрями",
                    "нульову довжину",
                    "C"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.LOW,
                    "Координати вектора AB, якщо A(1;2), B(4;6)",
                    "(3;4)",
                    "(5;8)",
                    "(-3;-4)",
                    "(4;6)",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.MEDIUM,
                    "Дано a=(2;3), b=(1;4). Знайдіть a+b",
                    "(3;7)",
                    "(1;-1)",
                    "(2;12)",
                    "(4;3)",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.MEDIUM,
                    "Дано a=(5;2), b=(3;7). Знайдіть a-b",
                    "(2;-5)",
                    "(8;9)",
                    "(-2;5)",
                    "(15;14)",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.MEDIUM,
                    "Дано a=(2;-3). Знайдіть 3a",
                    "(6;-9)",
                    "(5;0)",
                    "(2;-9)",
                    "(6;-3)",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.MEDIUM,
                    "Скалярний добуток (2;3)·(4;1) дорівнює",
                    "8",
                    "11",
                    "12",
                    "15",
                    "B"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.MEDIUM,
                    "Довжина вектора (3;4) дорівнює",
                    "5",
                    "7",
                    "12",
                    "25",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.HIGH,
                    "Координати вектора AB, якщо A(-2;5), B(3;-1)",
                    "(5;-6)",
                    "(1;4)",
                    "(-5;6)",
                    "(3;-1)",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть скалярний добуток a=(1;-2), b=(3;4)",
                    "-5",
                    "5",
                    "11",
                    "-11",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.HIGH,
                    "Вектори (2;4) і (1;2) є",
                    "перпендикулярними",
                    "колінеарними",
                    "протилежними",
                    "нульовими",
                    "B"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.HIGH,
                    "Вектори a=(2;1), b=(-1;2). Їх скалярний добуток",
                    "0",
                    "1",
                    "4",
                    "-4",
                    "A"
            ),

            new QuestionData(
                    "Вектори",
                    9,
                    Difficulty.HIGH,
                    "Знайдіть довжину вектора (-6;8)",
                    "10",
                    "12",
                    "14",
                    "100",
                    "A"
            ),

            // 19. Геометричні перетворення, 9 клас

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.LOW,
                    "Осьова симетрія виконується відносно",
                    "точки",
                    "прямої",
                    "кола",
                    "кута",
                    "B"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.LOW,
                    "Центральна симетрія виконується відносно",
                    "точки",
                    "прямої",
                    "відрізка",
                    "трикутника",
                    "A"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.LOW,
                    "Паралельне перенесення зберігає",
                    "довжини і кути",
                    "тільки площу",
                    "тільки напрям",
                    "тільки колір",
                    "A"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.LOW,
                    "Подібні трикутники мають",
                    "рівні сторони завжди",
                    "пропорційні сторони і рівні кути",
                    "різні кути",
                    "один кут",
                    "B"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.LOW,
                    "Поворот виконується навколо",
                    "прямої",
                    "точки",
                    "сторони",
                    "площі",
                    "B"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.MEDIUM,
                    "При паралельному перенесенні точка A(1;2) переходить за вектором (3;4). Нова точка",
                    "(4;6)",
                    "(3;4)",
                    "(-2;-2)",
                    "(1;6)",
                    "A"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.MEDIUM,
                    "Відображення точки (2;3) відносно осі Ox",
                    "(2;-3)",
                    "(-2;3)",
                    "(-2;-3)",
                    "(3;2)",
                    "A"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.MEDIUM,
                    "Відображення точки (2;3) відносно початку координат",
                    "(2;-3)",
                    "(-2;3)",
                    "(-2;-3)",
                    "(3;2)",
                    "C"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.MEDIUM,
                    "Коефіцієнт подібності 3 означає, що сторони",
                    "зменшуються в 3 рази",
                    "збільшуються в 3 рази",
                    "не змінюються",
                    "стають рівними 3",
                    "B"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.MEDIUM,
                    "Якщо трикутники подібні з коефіцієнтом 2, то площі відносяться як",
                    "2",
                    "4",
                    "8",
                    "1",
                    "B"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.HIGH,
                    "Точка A(4;-1) після центральної симетрії відносно початку координат перейде в",
                    "(-4;1)",
                    "(4;1)",
                    "(-4;-1)",
                    "(1;-4)",
                    "A"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.HIGH,
                    "Після перенесення на вектор (-2;5) точка (3;-1) перейде в",
                    "(1;4)",
                    "(5;-6)",
                    "(-1;3)",
                    "(3;5)",
                    "A"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.HIGH,
                    "Сторони подібних трикутників відносяться як 2:5. Площі відносяться як",
                    "2:5",
                    "4:25",
                    "8:125",
                    "5:2",
                    "B"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.HIGH,
                    "Якщо при гомотетії k=-2, то фігура",
                    "збільшується в 2 рази і змінює напрям відносно центра",
                    "зменшується в 2 рази",
                    "не змінюється",
                    "тільки повертається",
                    "A"
            ),

            new QuestionData(
                    "Геометричні перетворення",
                    9,
                    Difficulty.HIGH,
                    "Точка (1;0) після повороту на 90° проти годинникової стрілки навколо початку координат перейде в",
                    "(0;1)",
                    "(0;-1)",
                    "(-1;0)",
                    "(1;1)",
                    "A"
            )
    );
}
