{
  "layers": {
    "<#if data.isHorseArmor>horse_body<#else>humanoid</#if>": [
      {
        "texture": "${modid}:${registryname}"
      }
    ]<#if !data.isHorseArmor>,
    "humanoid_leggings": [
      {
        "texture": "${modid}:${registryname}"
      }
    ]</#if>
  }
}