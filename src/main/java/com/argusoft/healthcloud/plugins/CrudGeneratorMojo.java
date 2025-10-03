package com.argusoft.healthcloud.plugins;
import com.argusoft.healthcloud.plugins.data_configurator.model.ModelDataConfigurator;
import com.argusoft.healthcloud.plugins.helper.dto.EntityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;
import org.apache.maven.model.Resource;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;

import java.io.*;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.stream.Collectors;

import static com.argusoft.healthcloud.plugins.helper.util.Constants.CONFIG_FILE_PATH;
import static com.argusoft.healthcloud.plugins.helper.util.Utils.generateDirectories;
import static com.argusoft.healthcloud.plugins.helper.util.Utils.toSnakeCase;

@Slf4j
@Mojo(name = "generate-crud", defaultPhase = LifecyclePhase.GENERATE_SOURCES)
public class CrudGeneratorMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project}", required = true, readonly = true)
    private MavenProject project;

    @Parameter(property = "entityName", required = true)
    private String entityName;

    @Parameter(property = "fields", required = true)
    private String fieldsInput; // e.g., "id:Long,name:String,createdAt:Date"

    private Configuration freemarkerCfg;
    private Map<String, String> typeToImport = new HashMap<>(); // Cache for custom types -> full imports

    public void execute() throws MojoExecutionException {
        try {
            // Initialize FreeMarker
            freemarkerCfg = new Configuration(Configuration.VERSION_2_3_33);
            freemarkerCfg.setClassForTemplateLoading(this.getClass(), "/templates");
            // Generate each component
            Resource resource = (Resource) project.getResources().getFirst();
            String configPath = resource.getDirectory() + CONFIG_FILE_PATH;
            EntityConfig entityConfig = retrieveConfiguration(configPath);
            log.info(entityConfig.getFields().toString());
            String outputDir = project.getBasedir() + "/src/main/java/" + project.getGroupId().replace('.','/') + "/" + toSnakeCase(entityName);
            generateDirectories(outputDir);
            generateFile("Model.ftl", outputDir + "/model/" + entityName + ".java", ModelDataConfigurator.createDataModel(project.getGroupId() + ".model", entityName));
//            generateFile("response.ftl", outputDir + entityName + "Response.java", dataModel);
//            generateFile("mapper.ftl", outputDir + entityName + "Mapper.java", dataModel);
//            generateFile("repository.ftl", outputDir + entityName + "Repository.java", dataModel);
//            generateFile("service.ftl", outputDir + entityName + "Service.java", dataModel);
//            generateFile("serviceimpl.ftl", outputDir + entityName + "ServiceImpl.java", dataModel);
//            generateFile("controller.ftl", outputDir + entityName + "Controller.java", dataModel);

            // Add generated sources to project
            project.addCompileSourceRoot(outputDir);
        } catch (Exception e) {
            throw new MojoExecutionException("Failed to generate CRUD", e);
        }
    }

    private void generateFile(String templateName, String outputPath, Map<String, Object> dataModel) throws IOException, TemplateException {
        Template template = freemarkerCfg.getTemplate(templateName);
        try (Writer writer = new FileWriter(outputPath)) {
            template.process(dataModel, writer);
        }
    }

    private EntityConfig retrieveConfiguration(String path)  {
        ObjectMapper objectMapper = new ObjectMapper();
        try{
          return objectMapper.readValue(new File(path), EntityConfig.class);
        }
        catch (IOException e){
         throw new IllegalArgumentException("Could not parse config json:{}", e);        }
    }

    private String resolveImport(String type) {
        // Skip standard types (java.lang, primitives)
        if (type.matches("(?i)(int|long|double|float|boolean|byte|short|char|String|Integer|Long|Double|Float|Boolean|Byte|Short|Character|Object)")) {
            return null;
        }
        if (typeToImport.containsKey(type)) {
            return typeToImport.get(type);
        }

        try{
            // Scan project classpath with Reflections
            List<String> classpathElements = project.getCompileClasspathElements();
            URLClassLoader classLoader = new URLClassLoader(classpathElements.stream().map(File::new).map(File::toURI).map(URI::toURL).toArray(URL[]::new), getClass().getClassLoader());
            Reflections reflections = new Reflections(new ConfigurationBuilder()
                    .setUrls(ClasspathHelper.forClassLoader(classLoader))
                    .setScanners(new SubTypesScanner()));

            // Find classes matching the type (simple name)
            Set<Class<?>> matchingClasses = reflections.getSubTypesOf(Object.class).stream()
                    .filter(c -> c.getSimpleName().equals(type))
                    .collect(Collectors.toSet());

            if (matchingClasses.size() == 1) {
                String fullName = matchingClasses.iterator().next().getName();
                typeToImport.put(type, fullName);
                return fullName;
            } else if (matchingClasses.size() > 1) {
                getLog().warn("Multiple classes found for type: " + type + ". Using first: " + matchingClasses.iterator().next().getName());
                return matchingClasses.iterator().next().getName();
            }
            getLog().warn("No import found for custom type: " + type);
            return null;
        }
        catch (Exception e){
            throw  new IllegalArgumentException("Exception while processing imports:", e);
        }
    }
}