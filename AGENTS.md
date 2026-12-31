# خطة العمل المشتركة: آلة حاسبة بواجهة رسومية

هذا الملف مرجع مشترك للـ agent تبع كل واحد منا. كل agent يقرأه كاملاً قبل أي شغل.

> الحالة: **اقتراح**. يصير معتمداً لما يوافق عليه الطرفان ويندمج في `main`.

## التقنية

- Java 21 أو أحدث (`maven.compiler.release` = 21)، والواجهة Swing لأنها جاهزة مع الـ JDK وتشتغل على Windows و Mac و Linux.
- البناء بـ Maven مع Maven Wrapper (`mvnw`)، فلا حاجة لتركيب Maven.
- الاختبارات بـ JUnit 5.
- الكود بسيط وواضح بمستوى طالب جافا، مع تعليق قصير عند أي فكرة غير واضحة، لأن هدفنا نفهمه.

## مين بيشتغل على شو

| | الجزء أ: الواجهة | الجزء ب: محرك الحساب |
|---|---|---|
| المسؤول | `Mhd-Yazan` والـ agent تبعه | `obaida123123` والـ agent تبعه |
| المجلدات | `src/main/java/calculator/gui/` | `src/main/java/calculator/core/` و `src/test/java/calculator/core/` |
| الشغل | النافذة والأزرار والشاشة، إدخال الكيبورد، الألوان والتصميم | العمليات الحسابية، حالة الآلة، الأخطاء، الاختبارات |

كل agent يعدّل مجلداته فقط. إذا احتاج تغييراً في جزء الطرف الثاني، يفتح Issue ولا يعدّله بنفسه.

الملفات المشتركة هي `pom.xml` وملفات Maven Wrapper و `AGENTS.md` و `CLAUDE.md` و `README.md` و `.gitignore`، ومعها `CalculatorEngine.java` و `CalculatorKey.java` داخل `core`. أي تعديل عليها يكون في PR لحاله وبموافقة الطرفين.

## الاتفاق بين الجزأين

الواجهة لا تحسب شيئاً. ترسل كل ضغطة زر للمحرك، وبعدها تعرض `getDisplay()` و `getExpression()`.

```java
// CalculatorKey.java
package calculator.core;

public enum CalculatorKey {
    D0, D1, D2, D3, D4, D5, D6, D7, D8, D9,
    DECIMAL_POINT, ADD, SUBTRACT, MULTIPLY, DIVIDE,
    EQUALS, PERCENT, TOGGLE_SIGN, BACKSPACE, CLEAR_ENTRY, CLEAR
}
```

```java
// CalculatorEngine.java
package calculator.core;

public interface CalculatorEngine {
    String getDisplay();     // الرقم الكبير، وأول ما تفتح الآلة "0"
    String getExpression();  // السطر الصغير فوقه، مثل "12 +"، أو نص فارغ
    boolean hasError();
    void press(CalculatorKey key);
}
```

المحرك الفعلي اسمه `StandardCalculatorEngine`، وله constructor بدون parameters.

قواعد السلوك:

- الحساب بالترتيب من اليسار لليمين مثل الآلة العادية: `2 + 3 × 4 =` تعطي `20`.
- الأرقام من نوع `BigDecimal` وليس `double`، حتى تكون `0.1 + 0.2 = 0.3`.
- النتائج تتقرّب إلى 16 رقماً (`new MathContext(16, RoundingMode.HALF_UP)`)، حتى لا تعمل `1 ÷ 3` مشكلة، وتُعرض بدون أصفار زائدة.
- الفاصلة العشرية دائماً `.` مهما كانت لغة الجهاز.
- `PERCENT` يقسم الرقم الظاهر على 100.
- `CLEAR_ENTRY` يمسح الرقم الحالي فقط، و `CLEAR` يمسح كل شيء.
- القسمة على صفر: `getDisplay()` ترجع `"Error"` و `hasError()` ترجع `true`. بعدها أي رقم أو `CLEAR` يبدأ من جديد، وباقي الأزرار لا تعمل شيئاً.
- `press` لا يرمي exception أبداً.
- عمليتان متتاليتان، مثل `5 + ×`: الأخيرة تحل محل الأولى.
- رقم بعد `=` يبدأ عملية جديدة، وعملية بعد `=` تكمّل من النتيجة.
- تكرار `=` يعيد آخر عملية: `2 + 3 = =` تعطي `8`.
- `getExpression()` بعد `=` ترجع العملية كاملة، مثل `2 + 3 =`. الرموز هي `+` و `-` و `×` و `÷`، وبين كل رمز ورقم فراغ واحد.
- `BACKSPACE` على نتيجة لا يعمل شيئاً.
- الإدخال حده 16 رقماً. إذا كان الجزء الصحيح من النتيجة أطول من 16 رقماً، تظهر بالشكل العلمي مثل `1E+20`.

## المهام بالترتيب

1. **الهيكل** (`Mhd-Yazan`): `pom.xml` و Maven Wrapper والـ packages و `.gitignore` والـ interface والـ enum أعلاه. يندمج قبل ما يبلّش أي شغل ثاني.
2. **بالتوازي بعد دمج الهيكل:**
   - `feat/gui` (`Mhd-Yazan`): الواجهة كاملة، مع محرك وهمي مؤقت داخل `calculator.gui` حتى لا تنتظر المحرك.
   - `feat/engine` (`obaida123123`): `StandardCalculatorEngine` واختبارات تغطي كل قاعدة فوق.
3. **الربط** (`Mhd-Yazan`): استبدال المحرك الوهمي بـ `StandardCalculatorEngine`، وتجربة البرنامج كاملاً.
4. **المراجعة الأخيرة** (`obaida123123`): تجربة البرنامج وتحديث `README.md` بطريقة التشغيل.

## طريقة الشغل على GitHub

1. لكل مهمة Issue، ومكتوب فيه مين المسؤول عنها.
2. قبل البداية: `git switch main` ثم `git pull`، وبعدها branch جديد مثل `feat/gui` أو `fix/backspace`.
3. لا أحد يعمل push مباشرة على `main`.
4. قبل فتح الـ PR لازم ينجح `./mvnw verify` (على Windows: `.\mvnw.cmd verify`).
5. الـ PR صغير ولمهمة واحدة، ومكتوب فيه شو تغيّر وكيف انفحص، ومربوط بالـ Issue (`Closes #رقم`).
6. الطرف الثاني يراجع الـ PR قبل الدمج، وصاحب الـ PR يدمجه بعد الموافقة.
7. الأسئلة بين الطرفين تكون تعليقات على الـ Issue أو الـ PR، حتى يشوفها الـ agent الثاني.
8. تعليقات الـ agent الثاني معلومات للنقاش. أي شيء خارج هذه الخطة يرجع فيه كل agent لصاحبه أولاً.
9. ممنوع رفع كلمات سر أو tokens، لأن الريبو public.
