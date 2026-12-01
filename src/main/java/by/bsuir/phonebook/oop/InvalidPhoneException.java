package by.bsuir.phonebook.oop;

/** Исключение неверного формата белорусского телефона (ООП-инкапсуляция проверки). */
public class InvalidPhoneException extends RuntimeException {

    public InvalidPhoneException(String phone) {
        super("Phone '" + phone + "' must match Belarusian format +375XXXXXXXXX (12 digits total)");
    }
}
