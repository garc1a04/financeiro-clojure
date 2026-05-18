(ns financeiro.saldo-aceitacao-test
  (:require [midje.sweet :refer [after before fact against-background]]
            [cheshire.core :as json]
            [financeiro.auxiliares :refer :all]
            [financeiro.db :as db]
            [clj-http.client :as http]))

(against-background [(before :facts [(iniciar-servidor porta-padrao)
                                     (db/limpar)])
                     (after :facts (parar-servidor))]
                    (fact "O saldo inicial é 0" :aceitacao
                          (json/parse-string (conteudo "/saldo") true) => {:saldo 0})

                    (fact "O saldo é 10 quando a única transação é uma receita de 10"
                          :aceitacao
                          (http/post (endereco-para "/transacoes")
                                     {:content-type :json
                                      :body (json/generate-string {:valor 10
                                                                   :tipo "receita"})})
                          (json/parse-string (conteudo "/saldo") true) => {:saldo 10})

                    (fact "O saldo é 1000 quando criamos duas receitas de 2000
                    e uma despesa da 3000" :aceitacao
                          (http/post (endereco-para "/transacoes")
                                     {:content-type :json
                                      :body (json/generate-string {:valor 2000
                                                                   :tipo "receita"})})
                          (http/post (endereco-para "/transacoes")
                                     {:content-type :json
                                      :body (json/generate-string {:valor 2000
                                                                   :tipo "receita"})})
                          (http/post (endereco-para "/transacoes")
                                     {:content-type :json
                                      :body (json/generate-string {:valor 3000
                                                                   :tipo "despesa"})})
                          (json/parse-string (conteudo "/saldo") true) => {:saldo 1000})

                    (fact "O saldo é 1000 quando criamos duas receitas de 2000
                    e uma despesa da 3000" :aceitacao
                          (http/post (endereco-para "/transacoes") (receita 2000))
                          (http/post (endereco-para "/transacoes") (receita 2000))
                          (http/post (endereco-para "/transacoes") (despesa 3000))
                          (json/parse-string (conteudo "/saldo") true) => {:saldo 1000})

                    (fact "Rejeita uma transação sem valor" :aceitacao
                          (let [resposta (http/post (endereco-para "/transacoes")
                                                    (conteudo-como-json {:tipo "receita"}))]
                            (:status resposta) => 422))

                    (fact "Rejeita uma transação com valor negativo" :aceitacao
                          (let [resposta (http/post (endereco-para "/transacoes")
                                                    (receita -100))]
                            (:status resposta) => 422))

                    (fact "Rejeita uma transação com valor que não é um número"
                          :aceitacao
                          (let [resposta (http/post (endereco-para "/transacoes")
                                                    (receita "mil"))]
                            (:status resposta) => 422))

                    (fact "Rejeita uma transação sem tipo" :aceitacao
                          (let [resposta (http/post (endereco-para "/transacoes")
                                                    (conteudo-como-json {:valor 70}))]
                            (:status resposta) => 422))

                    (fact "Rejeita uma transação com tipo desconhecido" :aceitacao
                          (let [resposta (http/post (endereco-para "/transacoes")
                                                    (conteudo-como-json
                                                     {:valor 70
                                                      :tipo "investimento"}))]
                            (:status resposta) => 422)))

(def transacoes-aleatorias
  '({:valor 7.0M :tipo "despesa"}
    {:valor 88.0M :tipo "despesa"}
    {:valor 106.0M :tipo "despesa"}
    {:valor 8000.0M :tipo "receita"}))


(against-background [(before :facts [(iniciar-servidor porta-padrao) (db/limpar)])
                     (after :facts (parar-servidor))]
                    (fact "Não existem receitas" :aceitacao
                          (json/parse-string (conteudo "/receitas") true)
                          => {:transacoes '()})
                    (fact "Não existem despesas" :aceitacao
                          (json/parse-string (conteudo "/despesas") true)
                          => {:transacoes '()})
                    (fact "Não existem transacoes" :aceitacao
                          (json/parse-string (conteudo "/transacoes") true)
                          => {:transacoes '()}))

(against-background
 [(before :facts
          [(iniciar-servidor porta-padrao)
           (doseq [transacao transacoes-aleatorias]
             (db/registrar transacao))])
  (after :facts
         [(db/limpar)
          (parar-servidor)])]

 (fact "Existem 3 despesas" :aceitacao
       (count (:transacoes (json/parse-string
                            (conteudo "/despesas") true))) => 3)
 (fact "Existe 1 receita" :aceitacao
       (count (:transacoes (json/parse-string
                            (conteudo "/receitas") true))) => 1)
 (fact "Existem 4 transações" :aceitacao
       (count (:transacoes (json/parse-string
                            (conteudo "/transacoes") true))) => 4))