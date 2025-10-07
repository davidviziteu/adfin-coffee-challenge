package validation;

public interface IValidator<T> {

    void validate(T item) throws ValidationException;
}
