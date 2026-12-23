(ns object-persistence.demo
  (:require [object-persistence.core :refer :all]))
(save-object group1)                                        ;;စထုတ္ထ
(save-object student1)
(save-object student2)
(save-object card1)

(println "One-to-Many:" (group-students 100))

(println "Many-to-One:" (student-group 1))

(println "One-to-One:" (student-card 1))
(println "AND:"                                             ;;Query DSL စမ်းသပ်မယ်
         (query [:and [:= :type :student]
                 [:= :grade 5]]))

(println "OR:"
         (query [:or [:= :name "Aung"]
                 [:= :name "Ivan"]]))

(println "NOT:"
         (query [:not [:= :type :student]]))

(println "Projection:"                                      ;;အပိုလုပ်၁
         (project [:= :type :student]
                  [:name :grade]))
(delete-object 100)                                         ;;စမ်း

(println "Group:" (load-object 100))
(println "Student 1:" (load-object 1))
(println "Student 2:" (load-object 2))
(println "Card:" (load-object 200))

(try                                                        ;;Relationship Validation စမ်းသပ်မယ်
  (save-object {:id 3 :type :student
                :name "Alex" :group-id 999})
  (catch Exception e
    (println "Validation:" (.getMessage e))))