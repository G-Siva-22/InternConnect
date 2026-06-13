package com.example.spring_backend.config;

import com.example.spring_backend.model.AppUser;
import com.example.spring_backend.model.Application;
import com.example.spring_backend.model.ApplicationStatus;
import com.example.spring_backend.model.Company;
import com.example.spring_backend.model.Internship;
import com.example.spring_backend.model.Interview;
import com.example.spring_backend.model.Message;
import com.example.spring_backend.model.Notification;
import com.example.spring_backend.model.Role;
import com.example.spring_backend.model.Student;
import com.example.spring_backend.repository.AppUserRepository;
import com.example.spring_backend.repository.ApplicationRepository;
import com.example.spring_backend.repository.CompanyRepository;
import com.example.spring_backend.repository.InterviewRepository;
import com.example.spring_backend.repository.InternshipRepository;
import com.example.spring_backend.repository.MessageRepository;
import com.example.spring_backend.repository.NotificationRepository;
import com.example.spring_backend.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {
    private static final String ADMIN_EMAIL = "admin@internconnect.com";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final String STUDENT_PASSWORD = "Student@123";
    private static final String COMPANY_PASSWORD = "Company@123";

    private final AppUserRepository appUserRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;
    private final MessageRepository messageRepository;
    private final InterviewRepository interviewRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        seedStudents();
        seedCompanies();
        seedInternships();
        seedApplications();
        seedMessages();
        seedInterviews();
    }

    private void seedAdmin() {
        if (appUserRepository.existsByEmail(ADMIN_EMAIL)) {
            return;
        }

        appUserRepository.save(AppUser.builder()
            .name("InternConnect Admin")
            .email(ADMIN_EMAIL)
            .password(passwordEncoder.encode(ADMIN_PASSWORD))
            .role(Role.ADMIN)
            .build());
    }

    private void seedStudents() {
        demoStudents().forEach(student -> {
            AppUser user = appUserRepository.findByEmail(student.email())
                .orElseGet(() -> appUserRepository.save(AppUser.builder()
                    .name(student.name())
                    .email(student.email())
                    .password(passwordEncoder.encode(STUDENT_PASSWORD))
                    .role(Role.STUDENT)
                    .build()));

            Student profile = studentRepository.findByUser(user)
                .orElseGet(() -> Student.builder().user(user).build());
            profile.setPhone(student.phone());
            profile.setCollege(student.college());
            profile.setDepartment(student.department());
            profile.setSkills(student.skills());
            profile.setResumeUrl(student.resumeUrl());
            studentRepository.save(profile);
        });
    }

    private void seedCompanies() {
        demoCompanies().forEach(company -> {
            AppUser user = appUserRepository.findByEmail(company.email())
                .orElseGet(() -> appUserRepository.save(AppUser.builder()
                    .name(company.name())
                    .email(company.email())
                    .password(passwordEncoder.encode(COMPANY_PASSWORD))
                    .role(Role.COMPANY)
                    .build()));

            Company profile = companyRepository.findByUser(user)
                .orElseGet(() -> Company.builder().user(user).build());
            profile.setCompanyName(company.name());
            profile.setLocation(company.location());
            profile.setWebsite(company.website());
            profile.setDescription(company.description());
            companyRepository.save(profile);
        });
    }

    private void seedInternships() {
        demoInternships().forEach(internship -> {
            Company company = companyByEmail(internship.companyEmail());
            if (internshipRepository.existsByCompanyAndTitle(company, internship.title())) {
                return;
            }

            internshipRepository.save(Internship.builder()
                .company(company)
                .title(internship.title())
                .description(internship.description())
                .requirements(internship.requirements())
                .location(internship.location())
                .industryType(internship.industryType())
                .duration(internship.duration())
                .stipend(internship.stipend())
                .deadline(internship.deadline())
                .build());
        });
    }

    private void seedApplications() {
        demoApplications().forEach(application -> {
            Student student = studentByEmail(application.studentEmail());
            Internship internship = internshipByCompanyAndTitle(application.companyEmail(), application.internshipTitle());

            if (applicationRepository.existsByStudentAndInternship(student, internship)) {
                return;
            }

            Application saved = applicationRepository.save(Application.builder()
                .student(student)
                .internship(internship)
                .status(application.status())
                .coverLetter(application.coverLetter())
                .build());

            notifyOnce(
                student.getUser(),
                "Your application for " + internship.getTitle() + " is " + saved.getStatus().name()
            );
            notifyOnce(
                internship.getCompany().getUser(),
                student.getUser().getName() + " applied for " + internship.getTitle()
            );
        });
    }

    private void seedMessages() {
        demoMessages().forEach(message -> {
            AppUser sender = userByEmail(message.senderEmail());
            AppUser receiver = userByEmail(message.receiverEmail());
            if (messageRepository.existsBySenderAndReceiverAndContent(sender, receiver, message.content())) {
                return;
            }

            messageRepository.save(Message.builder()
                .sender(sender)
                .receiver(receiver)
                .content(message.content())
                .build());
            notifyOnce(receiver, "New message from " + sender.getName());
        });
    }

    private void seedInterviews() {
        demoInterviews().forEach(interview -> {
            Application application = applicationByStudentAndInternship(
                interview.studentEmail(),
                interview.companyEmail(),
                interview.internshipTitle()
            );

            if (interviewRepository.findByApplication(application).isPresent()) {
                return;
            }

            interviewRepository.save(Interview.builder()
                .application(application)
                .scheduledAt(interview.scheduledAt())
                .meetingLink(interview.meetingLink())
                .notes(interview.notes())
                .build());

            notifyOnce(
                application.getStudent().getUser(),
                "Interview scheduled for " + application.getInternship().getTitle() + " on " + interview.scheduledAt()
            );
        });
    }

    private void notifyOnce(AppUser user, String message) {
        if (notificationRepository.existsByUserAndMessage(user, message)) {
            return;
        }
        notificationRepository.save(Notification.builder()
            .user(user)
            .message(message)
            .build());
    }

    private AppUser userByEmail(String email) {
        return appUserRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalStateException("Demo user missing: " + email));
    }

    private Student studentByEmail(String email) {
        return studentRepository.findByUser(userByEmail(email))
            .orElseThrow(() -> new IllegalStateException("Demo student missing: " + email));
    }

    private Company companyByEmail(String email) {
        return companyRepository.findByUser(userByEmail(email))
            .orElseThrow(() -> new IllegalStateException("Demo company missing: " + email));
    }

    private Internship internshipByCompanyAndTitle(String companyEmail, String title) {
        return internshipRepository.findByCompanyAndTitle(companyByEmail(companyEmail), title)
            .orElseThrow(() -> new IllegalStateException("Demo internship missing: " + title));
    }

    private Application applicationByStudentAndInternship(String studentEmail, String companyEmail, String title) {
        return applicationRepository.findByStudentAndInternship(
                studentByEmail(studentEmail),
                internshipByCompanyAndTitle(companyEmail, title)
            )
            .orElseThrow(() -> new IllegalStateException("Demo application missing: " + studentEmail + " / " + title));
    }

    private List<MockStudent> demoStudents() {
        return List.of(
            new MockStudent("Aarav Mehta", "aarav.student@internconnect.com", "9876543101", "National Institute of Technology", "Computer Science", "Java, Spring Boot, MySQL, React", "/uploads/resumes/aarav-mehta.pdf"),
            new MockStudent("Diya Sharma", "diya.student@internconnect.com", "9876543102", "PES University", "Information Science", "React, UI Design, Figma, REST APIs", "/uploads/resumes/diya-sharma.pdf"),
            new MockStudent("Rohan Iyer", "rohan.student@internconnect.com", "9876543103", "SRM Institute of Science and Technology", "Electronics", "Python, Data Analysis, SQL, Machine Learning", "/uploads/resumes/rohan-iyer.pdf"),
            new MockStudent("Meera Nair", "meera.student@internconnect.com", "9876543104", "VIT Chennai", "Computer Science", "Node.js, JavaScript, MongoDB, Cloud Basics", "/uploads/resumes/meera-nair.pdf"),
            new MockStudent("Kabir Rao", "kabir.student@internconnect.com", "9876543105", "Manipal Institute of Technology", "Mechanical Engineering", "AutoCAD, Product Design, Excel, Operations", "/uploads/resumes/kabir-rao.pdf")
        );
    }

    private List<MockCompany> demoCompanies() {
        return List.of(
            new MockCompany("BluePeak Technologies", "hr@bluepeak.example", "Bengaluru", "https://bluepeak.example", "Cloud software company hiring backend and frontend interns."),
            new MockCompany("NovaGrid Analytics", "careers@novagrid.example", "Hyderabad", "https://novagrid.example", "Analytics firm focused on dashboards, reporting, and data workflows."),
            new MockCompany("PixelForge Studios", "talent@pixelforge.example", "Pune", "https://pixelforge.example", "Product design studio working on modern web and mobile interfaces."),
            new MockCompany("GreenVolt Energy", "internships@greenvolt.example", "Chennai", "https://greenvolt.example", "Renewable energy company with operations and engineering internships."),
            new MockCompany("FinEdge Labs", "campus@finedge.example", "Mumbai", "https://finedge.example", "Fintech lab building secure payment and lending products.")
        );
    }

    private List<MockInternship> demoInternships() {
        return List.of(
            new MockInternship("hr@bluepeak.example", "Backend Engineering Intern", "Work with Spring Boot services, REST APIs, and MySQL-backed workflows.", "Java, Spring Boot, SQL, Git", "Bengaluru", "Software Engineering", "6 months", new BigDecimal("18000.00"), LocalDate.now().plusDays(45)),
            new MockInternship("hr@bluepeak.example", "Frontend React Intern", "Build responsive dashboards and reusable components for SaaS products.", "React, JavaScript, CSS, API integration", "Remote", "Frontend Development", "4 months", new BigDecimal("15000.00"), LocalDate.now().plusDays(30)),
            new MockInternship("careers@novagrid.example", "Data Analyst Intern", "Prepare reporting datasets, build dashboards, and support analytics requests.", "Python, SQL, Excel, data visualization", "Hyderabad", "Data Analytics", "3 months", new BigDecimal("14000.00"), LocalDate.now().plusDays(28)),
            new MockInternship("careers@novagrid.example", "Business Intelligence Intern", "Assist BI teams with KPI definitions, report QA, and stakeholder dashboards.", "SQL, Power BI, communication", "Hyderabad", "Business Intelligence", "6 months", new BigDecimal("16000.00"), LocalDate.now().plusDays(40)),
            new MockInternship("talent@pixelforge.example", "Product Design Intern", "Design wireframes, prototypes, and polished UI flows for client products.", "Figma, UX research, visual design", "Pune", "Design", "3 months", new BigDecimal("12000.00"), LocalDate.now().plusDays(35)),
            new MockInternship("talent@pixelforge.example", "UI Developer Intern", "Convert design systems into accessible React components.", "React, Tailwind CSS, accessibility", "Pune", "Frontend Development", "5 months", new BigDecimal("15000.00"), LocalDate.now().plusDays(38)),
            new MockInternship("internships@greenvolt.example", "Operations Intern", "Support renewable energy project coordination, vendor tracking, and reports.", "Excel, operations, documentation", "Chennai", "Operations", "4 months", new BigDecimal("10000.00"), LocalDate.now().plusDays(42)),
            new MockInternship("internships@greenvolt.example", "Engineering Trainee Intern", "Assist engineering teams with site documentation and product analysis.", "Mechanical basics, AutoCAD, reporting", "Chennai", "Engineering", "6 months", new BigDecimal("13000.00"), LocalDate.now().plusDays(50)),
            new MockInternship("campus@finedge.example", "Fintech QA Intern", "Test web payment flows, document defects, and work with product teams.", "Manual testing, API basics, SQL", "Mumbai", "Quality Assurance", "3 months", new BigDecimal("12000.00"), LocalDate.now().plusDays(25)),
            new MockInternship("campus@finedge.example", "Security Analyst Intern", "Assist with access reviews, audit checklists, and basic vulnerability triage.", "Networking basics, security fundamentals, documentation", "Mumbai", "Cybersecurity", "6 months", new BigDecimal("17000.00"), LocalDate.now().plusDays(48))
        );
    }

    private List<MockApplication> demoApplications() {
        return List.of(
            new MockApplication("aarav.student@internconnect.com", "hr@bluepeak.example", "Backend Engineering Intern", ApplicationStatus.SHORTLISTED, "I have built REST APIs with Spring Boot and MySQL and would like to contribute to production backend workflows."),
            new MockApplication("diya.student@internconnect.com", "hr@bluepeak.example", "Frontend React Intern", ApplicationStatus.UNDER_REVIEW, "I have React and design-system experience and can support reusable dashboard components."),
            new MockApplication("rohan.student@internconnect.com", "careers@novagrid.example", "Data Analyst Intern", ApplicationStatus.SELECTED, "My academic projects include Python analysis and SQL reporting dashboards."),
            new MockApplication("meera.student@internconnect.com", "talent@pixelforge.example", "UI Developer Intern", ApplicationStatus.APPLIED, "I am comfortable turning UI designs into React interfaces and integrating APIs."),
            new MockApplication("kabir.student@internconnect.com", "internships@greenvolt.example", "Engineering Trainee Intern", ApplicationStatus.UNDER_REVIEW, "My mechanical background and AutoCAD skills match the trainee role requirements."),
            new MockApplication("aarav.student@internconnect.com", "campus@finedge.example", "Security Analyst Intern", ApplicationStatus.REJECTED, "I am interested in learning security operations and audit workflows."),
            new MockApplication("diya.student@internconnect.com", "talent@pixelforge.example", "Product Design Intern", ApplicationStatus.SHORTLISTED, "I have Figma and UX workflow experience from college design projects."),
            new MockApplication("meera.student@internconnect.com", "careers@novagrid.example", "Business Intelligence Intern", ApplicationStatus.APPLIED, "I can support SQL dashboards and stakeholder reporting.")
        );
    }

    private List<MockMessage> demoMessages() {
        return List.of(
            new MockMessage("hr@bluepeak.example", "aarav.student@internconnect.com", "Hi Aarav, your backend profile looks strong. Please keep your resume available for review."),
            new MockMessage("aarav.student@internconnect.com", "hr@bluepeak.example", "Thank you. I have updated my profile and am available for the next interview slot."),
            new MockMessage("careers@novagrid.example", "rohan.student@internconnect.com", "Congratulations Rohan, your application has moved to selected status."),
            new MockMessage("talent@pixelforge.example", "diya.student@internconnect.com", "Diya, we liked your design portfolio. Please share availability for a short discussion.")
        );
    }

    private List<MockInterview> demoInterviews() {
        return List.of(
            new MockInterview("aarav.student@internconnect.com", "hr@bluepeak.example", "Backend Engineering Intern", LocalDateTime.now().plusDays(3).withHour(11).withMinute(0), "https://meet.example/bluepeak-aarav", "Technical discussion on Java, REST APIs, and database design."),
            new MockInterview("diya.student@internconnect.com", "talent@pixelforge.example", "Product Design Intern", LocalDateTime.now().plusDays(4).withHour(15).withMinute(30), "https://meet.example/pixelforge-diya", "Portfolio review and product thinking discussion.")
        );
    }

    private record MockStudent(String name, String email, String phone, String college, String department, String skills, String resumeUrl) {
    }

    private record MockCompany(String name, String email, String location, String website, String description) {
    }

    private record MockInternship(String companyEmail, String title, String description, String requirements, String location, String industryType, String duration, BigDecimal stipend, LocalDate deadline) {
    }

    private record MockApplication(String studentEmail, String companyEmail, String internshipTitle, ApplicationStatus status, String coverLetter) {
    }

    private record MockMessage(String senderEmail, String receiverEmail, String content) {
    }

    private record MockInterview(String studentEmail, String companyEmail, String internshipTitle, LocalDateTime scheduledAt, String meetingLink, String notes) {
    }
}
