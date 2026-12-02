/*
package ua.ki241.lab3;

import java.sql.SQLException;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Profile("unsafe")
public class SqlController {

    private final SqlExecutor executor;

    public SqlController(SqlExecutor executor) {
        this.executor = executor;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("sql", "SELECT * FROM olympics;");
        return "sql-console";
    }

    @PostMapping("/")
    public String execute(
            @RequestParam("sql") String sql,
            Model model) {

        model.addAttribute("sql", sql);

        try {
            model.addAllAttributes(executor.execute(sql));
        } catch (SQLException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "sql-console";
    }

    @PostMapping("/search")
    public String search(
            @RequestParam("name") String name,
            Model model) {

        String sql = "SELECT * FROM athletes WHERE full_name = '"
                + name + "'";

        model.addAttribute("sql", sql);
        model.addAttribute("searchName", name);

        try {
            model.addAllAttributes(executor.execute(sql));
        } catch (SQLException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "sql-console";
    }
} */