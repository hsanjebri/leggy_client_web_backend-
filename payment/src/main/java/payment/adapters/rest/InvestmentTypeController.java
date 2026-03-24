package payment.adapters.rest;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import payment.domain.model.InvestmentTypeDefinition;
import payment.domain.repository.InvestmentTypeRepository;

import java.util.List;

@RestController
@RequestMapping("/financier/investment-types")
@AllArgsConstructor
public class InvestmentTypeController {
    private final InvestmentTypeRepository typeRepository;

    @PostMapping("/add-investment-type")
    public InvestmentTypeDefinition addType(@RequestBody InvestmentTypeDefinition type) {
        return typeRepository.save(type);
    }

    /**
     * List all investment types in the system.
     *
     * @return A list of all investment types.
     */
    @GetMapping("/list-investment-types")
    public List<InvestmentTypeDefinition> listTypes() {
        return typeRepository.findAll();
    }
}