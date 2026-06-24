package com.example.calculator;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView txtResult;
    private TextView txtExpression;
    private StringBuilder expressionStr = new StringBuilder();
    private boolean isResultDisplayed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtResult = findViewById(R.id.txtResult);
        txtExpression = findViewById(R.id.txtExpression);

        int[] numberIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot};
        View.OnClickListener numberClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button b = (Button) v;
                if (isResultDisplayed) {
                    expressionStr.setLength(0);
                    isResultDisplayed = false;
                }
                expressionStr.append(b.getText().toString());
                txtExpression.setText(expressionStr.toString());
            }
        };
        for (int id : numberIds) {
            findViewById(id).setOnClickListener(numberClickListener);
        }

        int[] operatorIds = {R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide,
                R.id.btnPercent, R.id.btnOpenBracket, R.id.btnCloseBracket};
        View.OnClickListener operatorClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button b = (Button) v;
                if (isResultDisplayed) {

                    String currentResult = txtResult.getText().toString();
                    expressionStr.setLength(0);
                    if (!currentResult.equals("Error") && !currentResult.equals("0")) {
                        expressionStr.append(currentResult);
                    }
                    isResultDisplayed = false;
                }
                expressionStr.append(b.getText().toString());
                txtExpression.setText(expressionStr.toString());
            }
        };
        for (int id : operatorIds) {
            findViewById(id).setOnClickListener(operatorClickListener);
        }


        findViewById(R.id.btnClear).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expressionStr.setLength(0);
                txtExpression.setText("");
                txtResult.setText("0");
                isResultDisplayed = false;
            }
        });

        findViewById(R.id.btnEqual).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String exp = expressionStr.toString();
                if (exp.isEmpty()) return;

                try {
                    String standardExpression = exp.replace("×", "*").replace("÷", "/");
                    double result = evaluate(standardExpression);

                    if (result == (long) result) {
                        txtResult.setText(String.valueOf((long) result));
                    } else {
                        txtResult.setText(String.valueOf(result));
                    }
                } catch (Exception e) {
                    txtResult.setText("Error");
                }
                isResultDisplayed = true;
            }
        });
    }
    private double evaluate(String expression) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm(); // addition
                    else if (eat('-')) x -= parseTerm(); // subtraction
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor(); // multiplication
                    else if (eat('/')) {
                        double divisor = parseFactor();
                        if (divisor == 0) throw new ArithmeticException("Divide by zero");
                        x /= divisor; // division
                    }
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor(); // unary plus
                if (eat('-')) return -parseFactor(); // unary minus

                double x;
                int startPos = this.pos;
                if (eat('(')) { // parentheses
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                if (eat('%')) x = x / 100.0; // percentage handler

                return x;
            }
        }.parse();
    }
}