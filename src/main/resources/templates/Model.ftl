package ${packageName};

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.argusoft.healthcloud.common.util.EntityAuditInfo;
<#list imports as import>
import ${import};
</#list>

@Entity
@Table(name = "${tableName}")
@Getter
@Setter
public class ${className} extends EntityAuditInfo {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer id;

@Column(nullable = false)
private UUID uuid;

<#list fields as field>
${field.annotations}
private ${field.type} ${field.name};

</#list>
}