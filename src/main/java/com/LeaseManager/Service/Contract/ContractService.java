package com.LeaseManager.Service.Contract;

import com.LeaseManager.Dto.Contract.*;
import com.LeaseManager.Entity.Client;
import com.LeaseManager.Entity.Contract;
import com.LeaseManager.Entity.Equipment;
import com.LeaseManager.Entity.EquipmentStatus;
import com.LeaseManager.Entity.Payment;
import com.LeaseManager.Entity.PaymentSchedule;
import com.LeaseManager.Entity.PaymentScheduleStatus;
import com.LeaseManager.Repository.ClientRepository;
import com.LeaseManager.Repository.ContractRepository;
import com.LeaseManager.Repository.EquipmentRepository;
import com.LeaseManager.Repository.PaymentScheduleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ContractService {

    private final ContractRepository contractRepository;
    private final ClientRepository clientRepository;
    private final EquipmentRepository equipmentRepository;
    private final PaymentScheduleRepository paymentScheduleRepository;
    private final ContractNumberGenerator contractNumberGenerator;

    public ContractService(ContractRepository contractRepository,
                           ClientRepository clientRepository,
                           EquipmentRepository equipmentRepository,
                           PaymentScheduleRepository paymentScheduleRepository,
                           ContractNumberGenerator contractNumberGenerator) {
        this.contractRepository = contractRepository;
        this.clientRepository = clientRepository;
        this.equipmentRepository = equipmentRepository;
        this.paymentScheduleRepository = paymentScheduleRepository;
        this.contractNumberGenerator = contractNumberGenerator;
    }

    @Transactional(readOnly = true)
    public List<ContractResponse> getAllContracts(String status, String search) {

        List<Contract> contracts;

        if (search != null && !search.isBlank()) {
            contracts = contractRepository.searchContracts(search);
        } else if (status != null && !status.isBlank()) {
            try {
                Contract.ContractStatus contractStatus = Contract.ContractStatus.valueOf(status.toUpperCase());
                contracts = contractRepository.findByStatus(contractStatus);
            } catch (IllegalArgumentException e) {
                contracts = contractRepository.findAll();
            }
        } else {
            contracts = contractRepository.findAll();
        }
        return toResponseList(contracts);
    }

    @Transactional(readOnly = true)
    public ContractResponse getContractById(Long contractId) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new EntityNotFoundException("Договор не найден с id: " + contractId));
        return toResponse(contract);

    }

    @Transactional
    public ContractResponse createContract(CreateContractRequest request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new EntityNotFoundException("Клиент не найден с id: " + request.getClientId()));

        Equipment equipment = equipmentRepository.findById(request.getEquipmentId())
                .orElseThrow(() -> new EntityNotFoundException("Оборудование не найдено с id: " + request.getEquipmentId()));

        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new IllegalStateException("Оборудование недоступно для лизинга. Текущий статус: " + equipment.getStatus());
        }

        String contractNumber = request.getContractNumber();
        if (contractNumber == null || contractNumber.isBlank()) {
            contractNumber = contractNumberGenerator.nextContractNumber();
        } else if (contractRepository.existsByContractNumber(contractNumber)) {
            throw new IllegalArgumentException("Договор с номером " + contractNumber + " уже существует");
        }

        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .client(client)
                .equipment(equipment)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalAmount(request.getTotalAmount())
                .interestRate(request.getInterestRate())
                .paymentPeriodMonths(request.getPeriodMonths())
                .status(Contract.ContractStatus.DRAFT)
                .description(request.getDescription())
                .build();

        return toResponse(contractRepository.save(contract));
    }

    @Transactional
    public ContractResponse updateContract(Long contractId, UpdateContractRequest request) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new EntityNotFoundException("Договор не найден с id: " + contractId));

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new EntityNotFoundException("Клиент не найден с id: " + request.getClientId()));

        Equipment equipment = equipmentRepository.findById(request.getEquipmentId())
                .orElseThrow(() -> new EntityNotFoundException("Оборудование не найдено с id: " + request.getEquipmentId()));

        String newNumber = request.getContractNumber();
        if (newNumber != null && !newNumber.isBlank()
                && contractRepository.existsByContractNumberAndIdNot(newNumber, contractId)) {
            throw new IllegalArgumentException("Договор с номером " + newNumber + " уже существует");
        }

        contract.setContractNumber(newNumber);
        contract.setClient(client);
        contract.setEquipment(equipment);
        contract.setStartDate(request.getStartDate());
        contract.setEndDate(request.getEndDate());
        contract.setTotalAmount(request.getTotalAmount());
        contract.setInterestRate(request.getInterestRate());
        contract.setPaymentPeriodMonths(request.getPeriodMonths());
        contract.setDescription(request.getDescription());

        return toResponse(contractRepository.save(contract));
    }

    @Transactional
    public ContractResponse changeStatus(Long contractId, ChangeContractStatusRequest request) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new EntityNotFoundException("Договор не найден с id: " + contractId));

        Contract.ContractStatus oldStatus = contract.getStatus();
        Contract.ContractStatus newStatus = request.getStatus();

        contract.setStatus(newStatus);

        Equipment equipment = contract.getEquipment();
        if (equipment != null) {
            if (newStatus == Contract.ContractStatus.ACTIVE && oldStatus != Contract.ContractStatus.ACTIVE) {
                equipment.setStatus(EquipmentStatus.LEASED);
                equipmentRepository.save(equipment);
            }
            else if ((newStatus == Contract.ContractStatus.CLOSED || newStatus == Contract.ContractStatus.CANCELLED)
                     && oldStatus == Contract.ContractStatus.ACTIVE) {
                equipment.setStatus(EquipmentStatus.AVAILABLE);
                equipmentRepository.save(equipment);
            }
        }
        return toResponse(contractRepository.save(contract));
    }

    @Transactional
    public void delete(Long contractId) {
        Contract contract = contractRepository.findById(contractId)
                        .orElseThrow(() -> new EntityNotFoundException("Договор не найден с id: " + contractId));

        Equipment equipment = contract.getEquipment();
        if(equipment != null && equipment.getStatus() == EquipmentStatus.LEASED)
        {
            equipment.setStatus(EquipmentStatus.AVAILABLE);
            equipmentRepository.save(equipment);
        }

        contractRepository.deleteById(contractId);
    }

    @Transactional
    public List<PaymentSchedule> generatePaymentSchedule(GeneratePaymentScheduleRequest request) {
        Contract contract = contractRepository.findById(request.getContractId())
                .orElseThrow(() -> new EntityNotFoundException("Договор не найден с id: " + request.getContractId()));

        paymentScheduleRepository.deleteByContractId(contract.getId());

        Integer periodsObj = request.getPeriods() != null ? request.getPeriods() : contract.getPaymentPeriodMonths();
        if (periodsObj == null || periodsObj <= 0) {
            throw new IllegalArgumentException("Необходимо указать количество периодов");
        }
        int periods = periodsObj;

        BigDecimal totalAmount = contract.getTotalAmount();
        BigDecimal annualRate = contract.getInterestRate();

        BigDecimal monthlyRate = annualRate != null
            ? annualRate.divide(BigDecimal.valueOf(100), 10, BigDecimal.ROUND_HALF_UP)
                      .divide(BigDecimal.valueOf(12), 10, BigDecimal.ROUND_HALF_UP)
            : BigDecimal.ZERO;

        BigDecimal one = BigDecimal.ONE;
        BigDecimal onePlusR = one.add(monthlyRate);
        BigDecimal onePlusRpowN = onePlusR.pow(periods);
        BigDecimal annuityFactor = monthlyRate.multiply(onePlusRpowN)
                .divide(onePlusRpowN.subtract(one), 10, BigDecimal.ROUND_HALF_UP);

        BigDecimal monthlyPayment = totalAmount.multiply(annuityFactor)
                .setScale(2, BigDecimal.ROUND_HALF_UP);

        LocalDate startDate = contract.getStartDate();
        BigDecimal remainingPrincipal = totalAmount;

        for (int i = 1; i <= periods; i++) {

            LocalDate paymentDate = startDate.plusMonths(i);

            BigDecimal interestPart = remainingPrincipal.multiply(monthlyRate)
                    .setScale(2, BigDecimal.ROUND_HALF_UP);

            BigDecimal principalPart = monthlyPayment.subtract(interestPart);

            if (i == periods) {
                principalPart = remainingPrincipal;
                monthlyPayment = principalPart.add(interestPart);
            }

            PaymentSchedule schedule = PaymentSchedule.builder()
                    .contract(contract)
                    .periodNumber(i)
                    .paymentDate(paymentDate)
                    .totalAmount(monthlyPayment)
                    .principalPart(principalPart)
                    .interestPart(interestPart)
                    .status(PaymentScheduleStatus.PENDING)
                    .build();

            Payment payment = Payment.builder()
                    .schedule(schedule)
                    .contract(contract)
                    .amount(monthlyPayment)
                    .dueDate(paymentDate.atStartOfDay())
                    .paymentType(Payment.PaymentType.PRINCIPAL)
                    .status(Payment.PaymentStatus.PENDING)
                    .build();

            schedule.addPayment(payment);
            paymentScheduleRepository.save(schedule);

            remainingPrincipal = remainingPrincipal.subtract(principalPart);
        }

        return paymentScheduleRepository.findByContractId(contract.getId());
    }

    @Transactional(readOnly = true)
    public ContractStatisticsDto getContractStatistics(Long contractId) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new EntityNotFoundException("Договор не найден с id: " + contractId));

        List<PaymentSchedule> schedules = paymentScheduleRepository.findByContractId(contractId);

        BigDecimal totalAmount = contract.getTotalAmount();
        BigDecimal paidAmount = BigDecimal.ZERO;
        int totalPayments = schedules.size();
        int paidPayments = 0;
        int overduePayments = 0;

        for (PaymentSchedule schedule : schedules) {
            if (schedule.getStatus() == PaymentScheduleStatus.PAID) {
                paidAmount = paidAmount.add(schedule.getTotalAmount());
                paidPayments++;
            } else if (schedule.getStatus() == PaymentScheduleStatus.OVERDUE) {
                overduePayments++;
            }
        }

        BigDecimal remainingAmount = totalAmount.subtract(paidAmount);

        return ContractStatisticsDto.builder()
                .totalAmount(totalAmount)
                .paidAmount(paidAmount)
                .remainingAmount(remainingAmount)
                .totalPayments(totalPayments)
                .paidPayments(paidPayments)
                .overduePayments(overduePayments)
                .build();
    }

    private ContractResponse toResponse(Contract contract) {
        return ContractResponse.builder()
                .id(contract.getId())
                .contractNumber(contract.getContractNumber())
                .clientName(contract.getClient().getFullName())
                .clientId(contract.getClient().getId())
                .equipmentId(contract.getEquipment().getId())
                .equipmentName(contract.getEquipment().getName())
                .totalAmount(contract.getTotalAmount())
                .interestRate(contract.getInterestRate())
                .paymentPeriodMonths(contract.getPaymentPeriodMonths())
                .status(contract.getStatus().name())
                .startDate(contract.getStartDate())
                .endDate(contract.getEndDate())
                .createdDate(contract.getCreatedDate())
                .build();
    }

    private List<ContractResponse> toResponseList(List<Contract> contracts) {
        return contracts.stream()
                .map(this::toResponse)
                .toList();
    }
}
