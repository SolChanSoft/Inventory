package javastart.inventory.service;

import javastart.inventory.domain.UsageType;
import javastart.inventory.repository.UsageTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsageTypeService {

    private final UsageTypeRepository usageTypeRepository;

    @Transactional(readOnly = true)
    public List<UsageType> findActiveUsageTypes() {
        return usageTypeRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<UsageType> findAll() {
        return usageTypeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<UsageType> search(String name, Boolean active) {
        String normalizedName = name == null ? "" : name.trim();
        return usageTypeRepository.search(normalizedName, active);
    }

    public UsageType save(String name) {
        String normalizedName = name == null ? "" : name.trim();

        if (normalizedName.isBlank()) {
            throw new IllegalArgumentException("용도명은 필수입니다.");
        }

        if (usageTypeRepository.existsByName(normalizedName)) {
            throw new IllegalArgumentException("이미 등록된 용도입니다.");
        }

        UsageType usageType = new UsageType();
        usageType.setName(normalizedName);
        usageType.setActive(true);

        return usageTypeRepository.save(usageType);
    }

    public UsageType update(Long id, String name, boolean active) {
        UsageType usageType = findById(id);

        String normalizedName = name == null ? "" : name.trim();

        if (normalizedName.isBlank()) {
            throw new IllegalArgumentException("용도명은 필수입니다.");
        }

        boolean changedName = !usageType.getName().equals(normalizedName);

        if (changedName && usageTypeRepository.existsByName(normalizedName)) {
            throw new IllegalArgumentException("이미 등록된 용도입니다.");
        }

        usageType.setName(normalizedName);
        usageType.setActive(active);

        return usageType;
    }

    public void changeActive(Long id, boolean active) {
        UsageType usageType = findById(id);
        usageType.setActive(active);
    }

    @Transactional(readOnly = true)
    public UsageType findById(Long id) {
        return usageTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("용도를 찾을 수 없습니다."));
    }
}