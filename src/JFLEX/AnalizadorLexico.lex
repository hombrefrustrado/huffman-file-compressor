package JFLEX;
%%
%int
%unicode
%class Lector

%%
[^] {
    Main.anyadirToken(yytext());
}

<<EOF>> {
    return YYEOF;
}