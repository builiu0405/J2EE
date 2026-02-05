package fit.hutech.BichLieu_1711.validators;
import fit.hutech.BichLieu_1711.entities.Category;
import fit.hutech.BichLieu_1711.validators.annotations.ValidCategoryId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
public class ValidCategoryIdValidator implements
ConstraintValidator<ValidCategoryId, Category> {
@Override
public boolean isValid(Category category,
ConstraintValidatorContext context) {
return category != null && category.getId() != null;
}
}
