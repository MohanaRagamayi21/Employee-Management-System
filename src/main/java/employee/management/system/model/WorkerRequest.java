package employee.management.system.model;

import java.math.BigDecimal;

import employee.management.system.enums.Designation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Data;

@Data
public class WorkerRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    @NotNull
    private Designation designation;

    @NotNull
    @Positive
    private BigDecimal dailyWageRate;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public Designation getDesignation() {
		return designation;
	}

	public void setDesignation(Designation designation) {
		this.designation = designation;
	}

	public BigDecimal getDailyWageRate() {
		return dailyWageRate;
	}

	public void setDailyWageRate(BigDecimal dailyWageRate) {
		this.dailyWageRate = dailyWageRate;
	}
    
    
}