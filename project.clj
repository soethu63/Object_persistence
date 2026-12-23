(defproject object-persistence "0.1.0-SNAPSHOT"
  :description "Object persistence system in Clojure"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]]
  :plugins [[lein-codox "0.10.8"]]
  :codox {:namespaces [object-persistence.core]}
  :repl-options {:init-ns object-persistence.core})