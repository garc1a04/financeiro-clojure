;; (ns financeiro.filtros-aceitacao-test
;;   (:require [midje.sweet :refer [before after fact against-background]]
;;             [cheshire.core :as json]
;;             [financeiro.auxiliares :refer :all]
;;             [clj-http.client :as http]
;;             [financeiro.db :as db]))


;; (def transacoes-aleatorias
;;   '({:valor 7.0M :tipo "despesa"}
;;     {:valor 88.0M :tipo "despesa"}
;;     {:valor 106.0M :tipo "despesa"}
;;     {:valor 8000.0M :tipo "receita"}))

;; (against-background
;;  [(before :facts (doseq [transacao transacoes-aleatorias] (db/registrar transacao)))
;;   (after :facts (db/limpar))]
;;  (fact "Existem 3 despesas" :aceitacao
;;        (count (:transacoes (json/parse-string
;;                             (conteudo "/despesas") true))) => 3)
;;  (fact "Existe 1 receita" :aceitacao
;;        (count (:transacoes (json/parse-string
;;                             (conteudo "/receitas") true))) => 1)
;;  (fact "Existem 4 transações" :aceitacao
;;        (count (:transacoes (json/parse-string
;;                             (conteudo "/transacoes") true))) => 4))