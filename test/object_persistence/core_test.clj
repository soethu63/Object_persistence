(ns object-persistence.core-test
  (:require [clojure.test :refer :all]
            [object-persistence.core :refer :all]))

(use-fixtures :each
              (fn [f]
                (with-redefs [database "test-database.edn"]
                  (spit database "{}")
                  (try
                    (f)
                    (finally
                      (.delete (java.io.File. database)))))))

(deftest persistence-test
  (save-object group1)
  (is (= group1 (load-object 100)))
  (delete-object 100)
  (is (nil? (load-object 100))))

(deftest relationship-test
  (doseq [obj [group1 student1 student2 card1]]
    (save-object obj))
  (is (= 2 (count (group-students 100))))
  (is (= group1 (student-group 1)))
  (is (= card1 (student-card 1))))

(deftest cascade-test
  (doseq [obj [group1 student1 student2 card1]]
    (save-object obj))
  (delete-object 100)
  (is (empty? (read-db))))

(deftest query-test
  (doseq [obj [group1 student1 student2 card1]]
    (save-object obj))
  (is (= [student1]
         (query [:and [:= :type :student]
                 [:= :grade 5]])))
  (is (= 2 (count
             (query [:or [:= :name "Aung"]
                     [:= :name "Ivan"]]))))
  (is (= 2 (count
             (query [:not [:= :type :student]]))))
  (is (= #{{:name "Aung" :grade 5}
           {:name "Ivan" :grade 4}}
         (set (project [:= :type :student]
                       [:name :grade])))))

(deftest validation-test
  (is (thrown? Exception (save-object student1)))
  (is (thrown? Exception (save-object card1)))
  (save-object group1)
  (save-object student1)
  (save-object card1)
  (is (thrown? Exception
               (save-object (assoc card1 :id 201)))))