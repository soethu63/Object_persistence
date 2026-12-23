(ns object-persistence.core
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]))

(def database "database.edn")            ;;Database ဖတ်ခြင်း

(defn read-db
  "Reads data from the database."
  []
  (if (.exists (io/file database))
    (edn/read-string (slurp database))
    {}))

(defn save-object                        ;;Object သိမ်းဆည်းခြင်းနှင့် ဆက်နွယ်မှုများ စစ်ဆေးခြင်း
  "Validates and saves an object."
  [object]
  (let [db (read-db)]
    (case (:type object)
      :student                             ;;Student ကို စစ်ဆေးခြင်း
      (when-not (= :group
                   (:type (get db (:group-id object))))
        (throw (ex-info "Group not found" {})))

      :card                                  ;;Card ကို စစ်ဆေးခြင်း
      (do
        (when-not (= :student
                     (:type (get db (:student-id object))))
          (throw (ex-info "Student not found" {})))

        (when (some #(and (= (:type %) :card)     ;;တစ်ယောက်မှာCardနှစ်ခုမရှိအောင်စစ်
                          (= (:student-id %) (:student-id object))
                          (not= (:id %) (:id object)))
                    (vals db))
          (throw (ex-info "Card already exists" {}))))
      nil)

    (spit database                           ;;ObjectကိုFileထဲသိမ်းဆည်းခြင်း
          (pr-str (assoc db (:id object) object)))
    object))

(defn load-object                            ;; ID အသုံးပြုပြီးObjectပြန်ယူခြင်း
  "Loads an object by ID."
  [id]
  (get (read-db) id))

(defn delete-object                          ;; Objectနှင့်မှီခိုနေသောObjectများကိုဆင့်ကဲဖျက်ခြင်း
  "Deletes an object and its dependent objects."
  [id]
  (let [db (read-db)
        object (get db id)]
    (doseq [child (vals db)
            :when (or
                    (and (= (:type object) :group)
                         (= (:group-id child) id))
                    (and (= (:type object) :student)
                         (= (:student-id child) id)))]
      (delete-object (:id child)))
    (spit database
          (pr-str (dissoc (read-db) id)))))

(def group1                                    ;;နမူနာObjectများသတ်မှတ်ခြင်း
  {:id 100 :type :group :name "26225"})

(def student1
  {:id 1 :type :student :name "Aung"
   :grade 5 :group-id 100})

(def student2
  {:id 2 :type :student :name "Ivan"
   :grade 4 :group-id 100})

(def card1
  {:id 200 :type :card
   :student-id 1 :number "ST001"})

(defn group-students                       ;;Groupတစ်ခုမှStudentအများကြီးကိုရယူခြင်း
  "Returns all students in a group."
  [group-id]
  (filter #(and (= (:type %) :student)
                (= (:group-id %) group-id))
          (vals (read-db))))

(defn student-group
  "Returns the group of a student."
  [student-id]
  (load-object (:group-id (load-object student-id))))

(defn student-card
  "Returns the card of a student."
  [student-id]
  (first
    (filter #(and (= (:type %) :card)
                  (= (:student-id %) student-id))
            (vals (read-db)))))
(defn matches?                                ;; Object တစ်ခုက Query သတ်မှတ်ချက်နဲ့ ကိုက်ညီလား စစ်ခြင်း
  "Checks whether an object matches a query."
  [object expr]
  (let [[op a b] expr]
    (case op
      := (= (get object a) b)
      :and (and (matches? object a)
                (matches? object b))
      :or (or (matches? object a)
              (matches? object b))
      :not (not (matches? object a)))))

(defn query                            ;;သတ်မှတ်ချက်နဲ့ ကိုက်ညီတဲ့ Object အားလုံး ရယူခြင်း
  "Finds objects matching a query."
  [expr]
  (filter #(matches? % expr)
          (vals (read-db))))

;; အပိုလိုအပ်ချက် — လိုအပ်တဲ့ Attribute များသာ ရွေးယူခြင်း

(defn project
  "Selects specified attributes from query results."
  [expr fields]
  (map #(select-keys % fields)
       (query expr)))
