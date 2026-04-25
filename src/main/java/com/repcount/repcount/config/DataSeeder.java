package com.repcount.repcount.config;

import com.repcount.repcount.model.Branch;
import com.repcount.repcount.model.Checkin;
import com.repcount.repcount.model.Member;
import com.repcount.repcount.model.Payment;
import com.repcount.repcount.model.User;
import com.repcount.repcount.repository.BranchRepository;
import com.repcount.repcount.repository.CheckinRepository;
import com.repcount.repcount.repository.MemberRepository;
import com.repcount.repcount.repository.PaymentRepository;
import com.repcount.repcount.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;
    private final CheckinRepository checkinRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed-data:false}")
    private boolean seedData;

    private final Random random = new Random();

    @Override
    public void run(String... args) {
        if (!seedData) {
            System.out.println("Skipping data seeding (app.seed-data=false)");
            return;
        }

        if (memberRepository.count() > 0) {
            System.out.println("Skipping data seeding (data already exists)");
            return;
        }

        System.out.println("Seeding database...");

        User owner = createOwner();
        List<Branch> branches = createBranches(owner);
        List<Member> members = createMembers(branches);
        createPayments(members);
        createCheckins(members);

        System.out.println("Seeding complete!");
    }

    private User createOwner() {
        User owner = new User();
        owner.setName("Arjun Kumar");
        owner.setEmail("arjun@repcount.in");
        owner.setPassword(passwordEncoder.encode("password123"));
        owner.setRole(User.Role.OWNER);
        User saved = userRepository.save(owner);
        System.out.println("Created owner: " + saved.getEmail());
        return saved;
    }

    private List<Branch> createBranches(User owner) {
        List<Branch> branches = new ArrayList<>();

        String[][] branchData = {
                {"RepCount Koramangala", "5th Block, Koramangala, Bangalore"},
                {"RepCount Indiranagar", "100 Feet Road, Indiranagar, Bangalore"},
                {"RepCount HSR Layout", "27th Main, HSR Layout, Bangalore"}
        };

        for (String[] data : branchData) {
            Branch branch = new Branch();
            branch.setName(data[0]);
            branch.setLocation(data[1]);
            branch.setOwner(owner);
            branches.add(branchRepository.save(branch));
        }

        System.out.println("Created 3 branches");
        return branches;
    }

    private List<Member> createMembers(List<Branch> branches) {
        List<Member> members = new ArrayList<>();

        String[][] memberData = {
                {"Rahul Sharma", "9876543210", "rahul.s@gmail.com", "Muscle gain"},
                {"Priya Reddy", "9845123456", "priya.r@gmail.com", "Fat loss"},
                {"Arun Krishnan", "9900112233", "arun.k@gmail.com", "Strength"},
                {"Sneha Iyer", "9880045678", "sneha.i@gmail.com", "Fat loss"},
                {"Vikram Nair", "9972233445", "vikram.n@gmail.com", "Endurance"},
                {"Ananya Menon", "9845678901", "ananya.m@gmail.com", "Maintain"},
                {"Karthik Rao", "9900887766", "karthik.r@gmail.com", "Muscle gain"},
                {"Divya Kumar", "9880123789", "divya.k@gmail.com", "Fat loss"},
                {"Rohan Desai", "9876001122", "rohan.d@gmail.com", "Strength"},
                {"Meera Pillai", "9845998877", "meera.p@gmail.com", "Flexibility"},
                {"Akash Gupta", "9900556677", "akash.g@gmail.com", "Muscle gain"},
                {"Nikhil Verma", "9880334455", "nikhil.v@gmail.com", "Fat loss"},
                {"Pooja Bhat", "9876778899", "pooja.b@gmail.com", "Maintain"},
                {"Siddharth Rao", "9845112233", "sid.r@gmail.com", "Strength"},
                {"Kavya Hegde", "9900334455", "kavya.h@gmail.com", "Fat loss"},
                {"Aditya Shetty", "9880667788", "aditya.s@gmail.com", "Muscle gain"},
                {"Ishita Joshi", "9876223344", "ishita.j@gmail.com", "Endurance"},
                {"Manish Agarwal", "9845556677", "manish.a@gmail.com", "Fat loss"},
                {"Ritu Singh", "9900778899", "ritu.s@gmail.com", "Maintain"},
                {"Harsh Patel", "9880112233", "harsh.p@gmail.com", "Muscle gain"},
                {"Tanvi Shah", "9876889900", "tanvi.s@gmail.com", "Fat loss"},
                {"Varun Menon", "9845334455", "varun.m@gmail.com", "Strength"},
                {"Neha Kapoor", "9900667788", "neha.k@gmail.com", "Flexibility"},
                {"Abhishek Rao", "9880445566", "abhishek.r@gmail.com", "Muscle gain"},
                {"Shreya Nair", "9876334455", "shreya.n@gmail.com", "Fat loss"},
                {"Gaurav Reddy", "9845778899", "gaurav.r@gmail.com", "Endurance"},
                {"Pallavi Das", "9900223344", "pallavi.d@gmail.com", "Maintain"},
                {"Rajesh Kumar", "9880778899", "rajesh.k@gmail.com", "Muscle gain"},
                {"Ayesha Khan", "9876445566", "ayesha.k@gmail.com", "Fat loss"},
                {"Deepak Murthy", "9845223344", "deepak.m@gmail.com", "Strength"}
        };

        String[] trainers = {"Ravi Trainer", "Suresh Coach", "Neha PT", "Self-directed"};
        Member.Plan[] plans = Member.Plan.values();

        for (int i = 0; i < memberData.length; i++) {
            String[] data = memberData[i];

            Member member = new Member();
            member.setName(data[0]);
            member.setPhone(data[1]);
            member.setEmail(data[2]);
            member.setGoal(data[3]);
            member.setTrainerName(trainers[i % trainers.length]);
            member.setPlan(plans[i % plans.length]);

            Branch branch;
            if (i % 5 < 3) branch = branches.get(0);
            else if (i % 5 == 3) branch = branches.get(1);
            else branch = branches.get(2);
            member.setBranch(branch);

            Member.MemberStatus status;
            LocalDate today = LocalDate.now();
            LocalDate startDate;
            LocalDate endDate;

            if (i < 3) {
                status = Member.MemberStatus.NEW;
                startDate = today.minusDays(random.nextInt(7));
                endDate = startDate.plusMonths(planMonths(member.getPlan()));
            } else if (i < 6) {
                status = Member.MemberStatus.OVERDUE;
                endDate = today.minusDays(1 + random.nextInt(15));
                startDate = endDate.minusMonths(planMonths(member.getPlan()));
            } else if (i < 10) {
                status = Member.MemberStatus.EXPIRING;
                endDate = today.plusDays(1 + random.nextInt(7));
                startDate = endDate.minusMonths(planMonths(member.getPlan()));
            } else {
                status = Member.MemberStatus.ACTIVE;
                startDate = today.minusDays(random.nextInt(60));
                endDate = startDate.plusMonths(planMonths(member.getPlan()));
            }

            member.setStatus(status);
            member.setPlanStartDate(startDate);
            member.setPlanEndDate(endDate);
            members.add(memberRepository.save(member));
        }

        System.out.println("Created 30 members");
        return members;
    }

    private void createPayments(List<Member> members) {
        LocalDate today = LocalDate.now();

        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);

            // Join payment for every member
            Payment joinPayment = new Payment();
            joinPayment.setMember(member);
            joinPayment.setBranch(member.getBranch());
            joinPayment.setPaymentMethod(random.nextBoolean() ? "UPI" : "Cash");
            joinPayment.setPaymentType(Payment.PaymentType.NEW_JOIN);
            joinPayment.setAmount(getPlanPrice(member.getPlan()));
            joinPayment.setPaidAt(member.getPlanStartDate().atTime(
                    10 + random.nextInt(8), random.nextInt(60)));
            paymentRepository.save(joinPayment);

            // Today's payments: members 10-14 paid today
            if (i >= 10 && i < 15) {
                Payment todayPayment = new Payment();
                todayPayment.setMember(member);
                todayPayment.setBranch(member.getBranch());
                todayPayment.setPaymentMethod("UPI");
                todayPayment.setPaymentType(Payment.PaymentType.RENEWAL);
                todayPayment.setAmount(getPlanPrice(member.getPlan()));
                todayPayment.setPaidAt(today.atTime(
                        9 + random.nextInt(8), random.nextInt(60)));
                paymentRepository.save(todayPayment);
            }
        }

        System.out.println("Created payments");
    }

    private BigDecimal getPlanPrice(Member.Plan plan) {
        return switch (plan) {
            case MONTHLY -> new BigDecimal("1500");
            case QUARTERLY -> new BigDecimal("4000");
            case YEARLY -> new BigDecimal("14000");
        };
    }

    private void createCheckins(List<Member> members) {
        LocalDate today = LocalDate.now();

        int[] checkinHours = {6, 7, 8, 9, 10, 17, 18, 18, 19, 19, 19, 19, 20, 20, 21};

        for (int i = 0; i < 15; i++) {
            Member member = members.get(i + 10);
            Checkin checkin = new Checkin();
            checkin.setMember(member);
            checkin.setBranch(member.getBranch());
            checkin.setCheckinAt(today.atTime(checkinHours[i], random.nextInt(60)));
            checkinRepository.save(checkin);
        }

        for (int day = 1; day <= 7; day++) {
            LocalDate pastDay = today.minusDays(day);
            int dailyCount = 8 + random.nextInt(10);

            for (int i = 0; i < dailyCount && i < members.size(); i++) {
                Member member = members.get(i);
                Checkin checkin = new Checkin();
                checkin.setMember(member);
                checkin.setBranch(member.getBranch());
                checkin.setCheckinAt(pastDay.atTime(
                        6 + random.nextInt(15), random.nextInt(60)));
                checkinRepository.save(checkin);
            }
        }

        System.out.println("Created check-ins");
    }

    private int planMonths(Member.Plan plan) {
        return switch (plan) {
            case MONTHLY -> 1;
            case QUARTERLY -> 3;
            case YEARLY -> 12;
        };
    }
}