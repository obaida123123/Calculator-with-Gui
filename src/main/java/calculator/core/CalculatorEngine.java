package calculator.core;

/**
 * الاتفاق بين الواجهة ومحرك الحساب.
 * الواجهة ترسل كل ضغطة زر إلى press، وبعدها تعرض getDisplay و getExpression.
 */
public interface CalculatorEngine {

    /** الرقم الكبير على الشاشة، وأول ما تفتح الآلة "0". */
    String getDisplay();

    /** السطر الصغير فوق الرقم، مثل "12 +"، أو نص فارغ. */
    String getExpression();

    /** ترجع true إذا صار خطأ، مثل القسمة على صفر. */
    boolean hasError();

    /** تنفّذ ضغطة زر واحدة، ولا ترمي exception أبداً. */
    void press(CalculatorKey key);
}
